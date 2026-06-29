export interface Category {
  id: number;
  categoryName: string;
}

export interface Item {
  id?: number | null;
  title: string;
  description: string;
  status: 'Lost' | 'Found' | 'Claimed';
  location: string;
  categoryId: number;
  categoryName?: string | null;
  reporterId: number;
  reporterName?: string;
  dateReported: string;
  imagePath?: string | null;
  highValue?: boolean;
}

export interface Claimant {
  id?: number;
  name: string;
  idNumber: string;
}

export interface Claim {
  id?: number;
  itemId: number;
  claimantId?: number;
  claimDate?: string;
}

export interface ClaimSubmission {
  claim: Claim;
  claimant: Claimant;
}

export interface DashboardMetrics {
  total: number;
  lost: number;
  found: number;
  claimed: number;
  unclaimed: number;
}

export interface StatusTrend {
  currentCount: number;
  previousCount: number;
  percentageChange: number;
}

export interface TrendMetrics {
  totalTrend: StatusTrend;
  lostTrend: StatusTrend;
  foundTrend: StatusTrend;
  claimedTrend: StatusTrend;
  unclaimedTrend: StatusTrend;
}

export interface AiChatRequest {
  message: string;
  recentMessages?: { role: 'user' | 'model'; content: string }[];
}

export interface AiChatResponse {
  reply: string;
}

export interface AiParseSearchResponse {
  keyword?: string | null;
  status?: string | null;
  categoryId?: number | null;
  year?: number | null;
  month?: number | null;
  reporterId?: number | null;
  location?: string | null;
}
