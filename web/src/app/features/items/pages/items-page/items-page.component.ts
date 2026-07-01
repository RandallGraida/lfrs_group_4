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

  categories: Category[] = [];

  reportFormOpen = true;
  reportType: 'Lost' | 'Found' = 'Lost';
  reportSuccessMessage = '';
  reportErrorMessage = '';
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

  getLocalISODateString(date: Date): string {
    const pad = (num: number) => String(num).padStart(2, '0');
    return date.getFullYear() +
      '-' + pad(date.getMonth() + 1) +
      '-' + pad(date.getDate()) +
      'T' + pad(date.getHours()) +
      ':' + pad(date.getMinutes()) +
      ':' + pad(date.getSeconds()) +
      '.' + String((date.getTime() % 1000)).padStart(3, '0');
  }

  submitReport(): void {
    if (this.reportType === 'Found') {
      this.reportSuccessMessage = 'Please surrender the item directly to the Campus Admin Office / Admin Room.';
      return;
    }

    if (!this.selectedZone) {
      this.reportErrorMessage = 'Please select a location on the map.';
      this.cdr.detectChanges();
      return;
    }

    if (this.reportForm.invalid || !this.reportForm.controls.location.value.trim()) {
      this.reportErrorMessage = 'Please fill out all required fields, including a valid location.';
      this.cdr.detectChanges();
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
      dateReported: this.getLocalISODateString(new Date()),
      highValue: this.reportType === 'Lost' ? (formVal.highValue || false) : false,
    };

    this.itemsService.registerItem(itemPayload).subscribe({
      next: () => {
        this.reportSuccessMessage = this.reportType === 'Lost'
          ? 'Report registered successfully!'
          : 'Found item cataloged successfully!';
        this.reportErrorMessage = '';
        this.resetReportForm();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.reportErrorMessage = err.error?.message || 'Failed to submit report. Ensure your account is allowed to submit reports.';
        this.cdr.detectChanges();
      },
    });
  }

  goToDashboard(): void {
    this.router.navigate(['/dashboard']);
  }
}
