import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { Item } from '../../../../core/models/models';
import { ItemsService } from '../../../items/services/items.service';
import { environment } from '../../../../../environments/environment';

@Component({
  standalone: true,
  selector: 'lfrs-archive-page',
  imports: [CommonModule],
  templateUrl: './archive-page.component.html',
})
export class ArchivePageComponent implements OnInit {
  private readonly itemsService = inject(ItemsService);
  private readonly cdr = inject(ChangeDetectorRef);

  items: Item[] = [];
  page = 1;
  totalPages = 1;
  errorMessage = '';
  selectedItem: Item | null = null;

  viewItem(item: Item): void {
    this.selectedItem = item;
    this.cdr.detectChanges();
  }

  closeDetails(): void {
    this.selectedItem = null;
    this.cdr.detectChanges();
  }

  getImgUrl(path: string | undefined | null): string {
    if (!path) return '';
    if (path.startsWith('http') || path.startsWith('data:')) {
      return path;
    }
    const backendOrigin = environment.apiBaseUrl.startsWith('http') ? environment.apiBaseUrl : '';
    return `${backendOrigin}/${path.replace(/^\/+/, '')}`;
  }

  ngOnInit(): void {
    this.loadItems();
  }

  loadItems(): void {
    console.log('loadItems called, page:', this.page);
    this.itemsService.getArchivedItems(this.page, 20).subscribe({
      next: (response) => {
        console.log('loadItems response:', response);
        this.items = response.items;
        this.totalPages = response.totalPages;
        this.errorMessage = '';
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('loadItems error:', err);
        this.errorMessage = 'Failed to load archived items.';
        this.items = [];
        this.cdr.detectChanges();
      },
    });
  }

  changePage(nextPage: number): void {
    if (nextPage < 1 || nextPage > this.totalPages) {
      return;
    }

    this.page = nextPage;
    this.loadItems();
  }
}
