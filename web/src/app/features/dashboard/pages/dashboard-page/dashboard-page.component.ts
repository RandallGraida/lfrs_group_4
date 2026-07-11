import { CommonModule } from '@angular/common';
import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DashboardMetrics, TrendMetrics, Item, StatusTrend, Category } from '../../../../core/models/models';
import { DashboardService } from '../../services/dashboard.service';
import { ItemsService } from '../../../items/services/items.service';
import { AiService } from '../../../../core/services/ai.service';
import { AuthService } from '../../../auth/services/auth.service';
import { environment } from '../../../../../environments/environment';

@Component({
  standalone: true,
  selector: 'lfrs-dashboard-page',
  imports: [CommonModule, FormsModule],
  templateUrl: './dashboard-page.component.html',
})
export class DashboardPageComponent implements OnInit {
  readonly authService = inject(AuthService);

  metrics: DashboardMetrics | null = null;
  trends: TrendMetrics | null = null;

  // Catalog State
  items: Item[] = [];
  categories: Category[] = [];
  currentPage = 1;
  pageSize = 10;
  totalElements = 0;
  totalPages = 1;

  searchKeyword = '';
  searchStatus = '';
  searchCategory = '';
  searchLocation = '';

  selectedItem: Item | null = null;
  matchedItems: Item[] = [];
  searchInterpretation = '';
  claimMessage = '';
  claimError = '';
  
  chatOpen = false;
  chatMessage = '';
  chatHistory: { role: 'user' | 'model'; content: string }[] = [];
  chatLoading = false;

  constructor(
    private readonly dashboardService: DashboardService,
    private readonly itemsService: ItemsService,
    private readonly aiService: AiService,
    private readonly cdr: ChangeDetectorRef,
  ) {}

  ngOnInit(): void {
    this.loadData();
    this.loadCategories();
    this.loadItems();
  }

  loadData(): void {
    this.dashboardService.getMetrics().subscribe({
      next: (m) => {
        console.log('GETMETRICS NEXT CALLBACK:', m);
        this.metrics = m;
        this.cdr.detectChanges();
      },
      error: (e) => {
        console.error('Failed to load metrics', e);
        this.cdr.detectChanges();
      },
    });

    this.dashboardService.getTrends().subscribe({
      next: (t) => {
        this.trends = t;
        this.cdr.detectChanges();
      },
      error: (e) => {
        console.error('Failed to load trends', e);
        this.cdr.detectChanges();
      },
    });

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

    this.dashboardService.getMetrics(criteria as any).subscribe({
      next: (m) => {
        this.metrics = m;
        this.cdr.detectChanges();
      },
      error: (e) => {
        console.error('Failed to reload live metrics', e);
        this.cdr.detectChanges();
      }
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

    if (!this.authService.isAdmin()) {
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
  }

  saveItemDetails(): void {
    if (!this.selectedItem) return;

    if (typeof this.selectedItem.categoryId === 'string') {
      this.selectedItem.categoryId = parseInt(this.selectedItem.categoryId, 10);
    }

    this.itemsService.updateItem(this.selectedItem).subscribe({
      next: (updatedItem) => {
        this.selectedItem = updatedItem;
        this.claimMessage = 'Item details saved successfully!';
        this.claimError = '';
        this.loadItems();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.claimError = err.error?.message || 'Failed to save item details.';
        this.claimMessage = '';
        this.cdr.detectChanges();
      }
    });
  }

  closeDetails(): void {
    this.selectedItem = null;
    this.matchedItems = [];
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

  getImgUrl(path: string | undefined | null): string {
    if (!path) return '';
    if (path.startsWith('http') || path.startsWith('data:')) {
      return path;
    }
    const backendOrigin = environment.apiBaseUrl.startsWith('http') ? environment.apiBaseUrl : '';
    return `${backendOrigin}/${path.replace(/^\/+/, '')}`;
  }

  toggleChat(): void {
    this.chatOpen = !this.chatOpen;
    if (this.chatOpen && this.chatHistory.length === 0) {
      this.chatHistory.push({
        role: 'model',
        content: 'Hello! I am the LFRS Assistant. How can I help you find or report items today?',
      });
    }
  }

  sendChatMessage(): void {
    if (!this.chatMessage.trim() || this.chatLoading) {
      return;
    }

    const userText = this.chatMessage;
    this.chatHistory.push({ role: 'user', content: userText });
    this.chatMessage = '';
    this.chatLoading = true;
    this.cdr.detectChanges();

    // Call chatbot endpoint
    this.aiService.chat(userText, this.chatHistory.slice(0, -1)).subscribe({
      next: (res) => {
        this.chatHistory.push({ role: 'model', content: res.reply });
        this.chatLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.chatHistory.push({
          role: 'model',
          content: 'Sorry, I am currently offline or experiencing issues. Fallback: Please visit the admin office.',
        });
        this.chatLoading = false;
        this.cdr.detectChanges();
      },
    });
  }

  getTrendClass(trend: StatusTrend | undefined): string {
    if (!trend || trend.percentageChange === 0) return 'text-slate-500';
    if (Number.isNaN(trend.percentageChange) || trend.percentageChange > 0) return 'text-emerald-600';
    if (trend.percentageChange < 0) return 'text-brand';
    return 'text-slate-500';
  }

  getTrendLabel(trend: StatusTrend | undefined): string {
    if (!trend) return 'No data';
    if (trend.currentCount === 0 && trend.previousCount === 0) return 'No data';
    if (Number.isNaN(trend.percentageChange)) return `New (${trend.currentCount} this month)`;
    if (trend.percentageChange === 0) return `No change (${trend.currentCount})`;

    const rounded = Math.round(Math.abs(trend.percentageChange));
    const diff = trend.currentCount - trend.previousCount;
    const sign = diff > 0 ? '+' : '';
    return `${rounded}% (${sign}${diff}) vs last month`;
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
