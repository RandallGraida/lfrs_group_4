import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { Item } from '../../../../core/models/models';
import { ItemsService } from '../../../items/services/items.service';

@Component({
  standalone: true,
  selector: 'lfrs-archive-page',
  imports: [CommonModule],
  templateUrl: './archive-page.component.html',
})
export class ArchivePageComponent implements OnInit {
  private readonly itemsService = inject(ItemsService);

  items: Item[] = [];
  page = 1;
  totalPages = 1;
  errorMessage = '';

  ngOnInit(): void {
    this.loadItems();
  }

  loadItems(): void {
    this.itemsService.getArchivedItems(this.page, 20).subscribe({
      next: (response) => {
        this.items = response.items;
        this.totalPages = response.totalPages;
        this.errorMessage = '';
      },
      error: () => {
        this.errorMessage = 'Failed to load archived items.';
        this.items = [];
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
