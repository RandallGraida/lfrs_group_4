import { CommonModule } from '@angular/common';
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DashboardMetrics, TrendMetrics, Item, StatusTrend } from '../../../../core/models/models';
import { DashboardService } from '../../services/dashboard.service';
import { ItemsService } from '../../../items/services/items.service';
import { AiService } from '../../../../core/services/ai.service';

@Component({
  standalone: true,
  selector: 'lfrs-dashboard-page',
  imports: [CommonModule, FormsModule],
  templateUrl: './dashboard-page.component.html',
})
export class DashboardPageComponent implements OnInit {
  metrics: DashboardMetrics | null = null;
  trends: TrendMetrics | null = null;
  recentItems: Item[] = [];
  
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

    this.itemsService.list(1, 5).subscribe({
      next: (res) => {
        this.recentItems = res.items;
        this.cdr.detectChanges();
      },
      error: (e) => {
        console.error('Failed to load recent items', e);
        this.cdr.detectChanges();
      },
    });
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
