import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Category, Item, ClaimSubmission } from '../../../../core/models/models';
import { ItemsService } from '../../services/items.service';
import { AuthService } from '../../../auth/services/auth.service';
import { AiService } from '../../../../core/services/ai.service';

@Component({
  standalone: true,
  selector: 'lfrs-items-page',
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './items-page.component.html',
  styles: [`
    .zone-polygon {
      fill: transparent;
      stroke: transparent;
    }
    .zone-polygon:hover {
      fill: rgba(169, 50, 38, 0.35);
      stroke: #a93226;
      stroke-width: 2px;
    }
    .zone-polygon.selected {
      fill: rgba(169, 50, 38, 0.5);
      stroke: #a93226;
      stroke-width: 2px;
    }
  `],
})
export class ItemsPageComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  readonly authService = inject(AuthService);
  readonly itemsService = inject(ItemsService);
  readonly aiService = inject(AiService);
  private readonly router = inject(Router);
  private readonly cdr = inject(ChangeDetectorRef);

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
  selectedZone: string | null = null;
  selectedFloor = '';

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
      next: (cats) => {
        this.categories = cats;
        this.cdr.detectChanges();
      },
      error: (e) => {
        console.error('Failed to load categories', e);
        this.cdr.detectChanges();
      },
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
        console.log('LOADITEMS NEXT CALLBACK:', res);
        this.items = res.items;
        this.totalElements = res.totalItems;
        this.totalPages = res.totalPages;
        this.cdr.detectChanges();
      },
      error: (e) => {
        console.error('Failed to load items', e);
        this.cdr.detectChanges();
      },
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
        this.cdr.detectChanges();
      },
      error: () => {
        this.searchInterpretation = 'AI parsing unavailable. Using direct text search.';
        this.applyFilters();
        this.cdr.detectChanges();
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
        this.cdr.detectChanges();
      },
      error: () => {
        this.selectedItem = item;
        this.cdr.detectChanges();
      },
    });

    this.itemsService.getMatches(item.id).subscribe({
      next: (matches) => {
        this.matchedItems = matches;
        this.cdr.detectChanges();
      },
      error: () => {
        this.matchedItems = [];
        this.cdr.detectChanges();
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
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.claimError = 'Failed to submit claim. Please try again.';
        this.claimMessage = '';
        this.cdr.detectChanges();
      },
    });
  }

  setReportType(type: 'Lost' | 'Found'): void {
    this.reportType = type;
    this.reportSuccessMessage = '';
    this.reportErrorMessage = '';
  }

  selectMapZone(zone: string): void {
    this.selectedZone = zone;
    if (zone === 'Building (Main Complex)') {
      this.selectedFloor = '1st Floor';
      this.reportForm.controls.location.setValue('Building (Main Complex) - 1st Floor');
    } else {
      this.selectedFloor = '';
      this.reportForm.controls.location.setValue(zone);
    }
  }

  onFloorChange(floor: string): void {
    this.selectedFloor = floor;
    if (this.selectedZone === 'Building (Main Complex)') {
      this.reportForm.controls.location.setValue(`Building (Main Complex) - ${floor}`);
    }
  }

  onLocationInput(event: Event): void {
    const val = (event.target as HTMLInputElement).value;
    this.updateMapHighlightFromText(val);
  }

  updateMapHighlightFromText(text: string): void {
    if (!text) {
      this.selectedZone = null;
      this.selectedFloor = '';
      return;
    }

    const lower = text.toLowerCase();
    if (lower.includes('kubos') || lower.includes('leon arcillas')) {
      this.selectedZone = 'Kubos and Leon Arcillas';
      this.selectedFloor = '';
    } else if (lower.includes('canteen')) {
      this.selectedZone = 'Canteen';
      this.selectedFloor = '';
    } else if (lower.includes('near court')) {
      this.selectedZone = 'Near Court';
      this.selectedFloor = '';
    } else if (lower.includes('court')) {
      this.selectedZone = 'Court';
      this.selectedFloor = '';
    } else if (lower.includes('parking') || lower.includes('gate')) {
      this.selectedZone = 'Parking and Gate';
      this.selectedFloor = '';
    } else if (lower.includes('building') || lower.includes('main complex')) {
      this.selectedZone = 'Building (Main Complex)';
      if (lower.includes('1st')) {
        this.selectedFloor = '1st Floor';
      } else if (lower.includes('2nd')) {
        this.selectedFloor = '2nd Floor';
      } else if (lower.includes('3rd')) {
        this.selectedFloor = '3rd Floor';
      } else if (lower.includes('4th')) {
        this.selectedFloor = '4th Floor';
      } else {
        this.selectedFloor = '';
      }
    } else {
      this.selectedZone = null;
      this.selectedFloor = '';
    }
  }

  resetReportForm(): void {
    this.reportForm.reset();
    this.selectedZone = null;
    this.selectedFloor = '';
  }

  submitReport(): void {
    if (this.reportType === 'Found' && !this.authService.isAdmin()) {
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
      status: this.reportType,
      reporterId: user.id || 1,
      dateReported: new Date().toISOString(),
      highValue: this.reportType === 'Lost' ? (formVal.highValue || false) : false,
    };

    this.itemsService.registerItem(itemPayload).subscribe({
      next: () => {
        this.reportSuccessMessage = this.reportType === 'Lost'
          ? 'Report registered successfully!'
          : 'Found item cataloged successfully!';
        this.reportErrorMessage = '';
        this.resetReportForm();
        this.loadItems();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.reportErrorMessage = err.error?.message || 'Failed to submit report. Ensure your account is allowed to submit reports.';
        this.cdr.detectChanges();
      },
    });
  }

  toggleReportForm(): void {
    this.reportFormOpen = !this.reportFormOpen;
    this.reportSuccessMessage = '';
    this.reportErrorMessage = '';
    if (this.reportFormOpen) {
      this.resetReportForm();
    }
  }

  goToDashboard(): void {
    this.router.navigate(['/dashboard']);
  }

  updateSelectedStatus(status: Item['status']): void {
    if (!this.selectedItem?.id) {
      return;
    }

    this.itemsService.updateStatus(this.selectedItem.id, status).subscribe({
      next: (updatedItem) => {
        this.selectedItem = updatedItem;
        this.loadItems();
        this.cdr.detectChanges();
      },
      error: () => {
        this.claimError = 'Failed to update item status.';
        this.cdr.detectChanges();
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
        this.cdr.detectChanges();
      },
      error: () => {
        this.claimError = 'Failed to update high-value classification.';
        this.cdr.detectChanges();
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
