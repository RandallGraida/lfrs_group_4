import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Category, Item, ClaimSubmission } from '../../../../core/models/models';
import { ItemsService } from '../../services/items.service';
import { AuthService } from '../../../auth/services/auth.service';
import { AiService } from '../../../../core/services/ai.service';

@Component({
  standalone: true,
  selector: 'lfrs-items-page',
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './items-page.component.html',
})
export class ItemsPageComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  readonly authService = inject(AuthService);
  readonly itemsService = inject(ItemsService);
  readonly aiService = inject(AiService);

  // Data lists
  items: Item[] = [];
  categories: Category[] = [];

  // Pagination & Search
  currentPage = 1;
  pageSize = 10;
  totalElements = 0;
  totalPages = 1;

  searchKeyword = '';
  searchStatus = '';
  searchCategory = '';
  searchLocation = '';

  // Modals & Panels State
  selectedItem: Item | null = null;
  matchedItems: Item[] = [];
  claimantName = '';
  claimantStudentNumber = '';
  claimMessage = '';
  claimError = '';

  reportFormOpen = false;
  reportType: 'Lost' | 'Found' = 'Lost';
  reportSuccessMessage = '';
  reportErrorMessage = '';
  searchInterpretation = '';

  // Report Form Group
  readonly reportForm = this.fb.nonNullable.group({
    title: ['', [Validators.required]],
    description: ['', [Validators.required]],
    categoryId: [null as unknown as number, [Validators.required]],
    location: ['', [Validators.required]],
    highValue: [false],
  });

  ngOnInit(): void {
    this.loadCategories();
    this.loadItems();
  }

  loadCategories(): void {
    this.itemsService.getCategories().subscribe({
      next: (cats) => (this.categories = cats),
      error: (e) => console.error('Failed to load categories', e),
    });
  }

  loadItems(): void {
    const criteria: Record<string, string | number | undefined> = {
      keyword: this.searchKeyword || undefined,
      status: this.searchStatus || undefined,
      categoryId: this.searchCategory ? parseInt(this.searchCategory, 10) : undefined,
      location: this.searchLocation || undefined,
    };

    this.itemsService.list(this.currentPage, this.pageSize, criteria).subscribe({
      next: (res) => {
        this.items = res.items;
        this.totalElements = res.totalItems;
        this.totalPages = res.totalPages;
      },
      error: (e) => console.error('Failed to load items', e),
    });
  }

  runAiSearch(): void {
    if (!this.searchKeyword.trim()) {
      this.searchInterpretation = '';
      this.applyFilters();
      return;
    }

    this.aiService.parseSearch(this.searchKeyword).subscribe({
      next: (criteria) => {
        this.searchKeyword = criteria.keyword ?? this.searchKeyword;
        this.searchStatus = criteria.status ?? '';
        this.searchCategory = criteria.categoryId ? String(criteria.categoryId) : '';
        this.searchLocation = criteria.location ?? '';
        this.searchInterpretation = 'Search refined using the Spring AI parser.';
        this.applyFilters();
      },
      error: () => {
        this.searchInterpretation = 'AI parsing unavailable. Using direct text search.';
        this.applyFilters();
      },
    });
  }

  applyFilters(): void {
    this.currentPage = 1;
    this.loadItems();
  }

  resetFilters(): void {
    this.searchKeyword = '';
    this.searchStatus = '';
    this.searchCategory = '';
    this.searchLocation = '';
    this.currentPage = 1;
    this.loadItems();
  }

  onPageChange(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
      this.loadItems();
    }
  }

  onPageSizeChange(size: number): void {
    this.pageSize = size;
    this.currentPage = 1;
    this.loadItems();
  }

  viewItem(item: Item): void {
    this.claimantName = '';
    this.claimantStudentNumber = '';
    this.claimMessage = '';
    this.claimError = '';
    this.matchedItems = [];

    if (!item.id) {
      this.selectedItem = item;
      return;
    }

    this.itemsService.getById(item.id).subscribe({
      next: (loadedItem) => {
        this.selectedItem = loadedItem;
      },
      error: () => {
        this.selectedItem = item;
      },
    });

    this.itemsService.getMatches(item.id).subscribe({
      next: (matches) => {
        this.matchedItems = matches;
      },
      error: () => {
        this.matchedItems = [];
      },
    });
  }

  closeDetails(): void {
    this.selectedItem = null;
    this.matchedItems = [];
  }

  submitClaim(): void {
    if (!this.selectedItem || !this.claimantName || !this.claimantStudentNumber) {
      this.claimError = 'Please fill out all claimant details.';
      return;
    }

    const payload: ClaimSubmission = {
      claim: {
        itemId: this.selectedItem.id!,
      },
      claimant: {
        name: this.claimantName,
        idNumber: this.claimantStudentNumber,
      },
    };

    this.itemsService.submitClaim(payload).subscribe({
      next: () => {
        this.claimMessage = 'Claim submitted successfully!';
        this.claimError = '';
        this.loadItems(); // reload to reflect "Claimed" status
        if (this.selectedItem) {
          this.selectedItem.status = 'Claimed';
        }
      },
      error: (err) => {
        this.claimError = 'Failed to submit claim. Please try again.';
        this.claimMessage = '';
      },
    });
  }

  setReportType(type: 'Lost' | 'Found'): void {
    this.reportType = type;
    this.reportSuccessMessage = '';
    this.reportErrorMessage = '';
  }

  submitReport(): void {
    if (this.reportType === 'Found') {
      // Found items are surrendered to admin directly
      this.reportSuccessMessage = 'Please surrender the item directly to the Campus Admin Office.';
      return;
    }

    if (this.reportForm.invalid) {
      this.reportErrorMessage = 'Please fill out all required fields.';
      return;
    }

    const user = this.authService.currentUser();
    if (!user) {
      this.reportErrorMessage = 'You must be signed in to submit a report.';
      return;
    }

    const formVal = this.reportForm.getRawValue();
    const itemPayload: Item = {
      title: formVal.title,
      description: formVal.description,
      categoryId: formVal.categoryId,
      location: formVal.location,
      status: 'Lost',
      reporterId: user.id || 1,
      dateReported: new Date().toISOString(),
      highValue: formVal.highValue || false,
    };

    this.itemsService.registerItem(itemPayload).subscribe({
      next: () => {
        this.reportSuccessMessage = 'Report registered successfully!';
        this.reportErrorMessage = '';
        this.reportForm.reset();
        this.loadItems();
      },
      error: (err) => {
        this.reportErrorMessage = err.error?.message || 'Failed to submit report. Ensure your account is allowed to submit Lost reports.';
      },
    });
  }

  toggleReportForm(): void {
    this.reportFormOpen = !this.reportFormOpen;
    this.reportSuccessMessage = '';
    this.reportErrorMessage = '';
  }

  updateSelectedStatus(status: Item['status']): void {
    if (!this.selectedItem?.id) {
      return;
    }

    this.itemsService.updateStatus(this.selectedItem.id, status).subscribe({
      next: (updatedItem) => {
        this.selectedItem = updatedItem;
        this.loadItems();
      },
      error: () => {
        this.claimError = 'Failed to update item status.';
      },
    });
  }

  toggleClassification(): void {
    if (!this.selectedItem?.id) {
      return;
    }

    this.itemsService.updateClassification(this.selectedItem.id, !this.selectedItem.highValue).subscribe({
      next: (updatedItem) => {
        this.selectedItem = updatedItem;
        this.loadItems();
      },
      error: () => {
        this.claimError = 'Failed to update high-value classification.';
      },
    });
  }

  getStatusBadgeClass(status: Item['status']): string {
    switch (status) {
      case 'Lost':
        return 'bg-[rgba(169,50,38,0.1)] text-brand';
      case 'Found':
        return 'bg-[rgba(39,174,96,0.1)] text-emerald-600';
      case 'Claimed':
        return 'bg-[rgba(102,82,75,0.1)] text-muted';
    }
  }
}
