export interface PaginatedResponseModel<T> {
  items: T[];
  totalItems: number;
  totalPages: number;
  page: number;
  size: number;
  hasNext: boolean;
  hasPrevious: boolean;
}
