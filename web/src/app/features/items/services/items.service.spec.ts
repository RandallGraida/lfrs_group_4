import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { ItemsService } from './items.service';

describe('ItemsService', () => {
  let service: ItemsService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(ItemsService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('requests the paginated items endpoint with defaults', () => {
    service.list().subscribe();

    const request = httpMock.expectOne('http://localhost:8080/api/items?page=1&size=10');
    expect(request.request.method).toBe('GET');
    request.flush({
      items: [],
      totalItems: 0,
      totalPages: 1,
      page: 1,
      size: 10,
      hasNext: false,
      hasPrevious: false,
    });
  });
});
