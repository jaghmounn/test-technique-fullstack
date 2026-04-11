import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { Product } from '../models/product.model';

@Injectable({
  providedIn: 'root'
})
export class ProductService {
  private readonly apiUrl = environment.apiUrl;
  private readonly endpoint = '/products';

  constructor(private http: HttpClient) {}

  // Fetch the list of products from the backend API.
  // This is the main entry point for the product page.
  getProducts(): Observable<Product[]> {
    return this.http
      .get<Product[]>(this.buildUrl())
      .pipe(catchError(this.handleError));
  }

  // Construct the full API URL once so it’s easy to change later.
  private buildUrl(): string {
    return `${this.apiUrl}${this.endpoint}`;
  }

  // Handle HTTP errors consistently for the product service.
  private handleError(error: any): Observable<never> {
    console.error('Product service error:', error);
    return throwError(() => new Error(this.getErrorMessage(error)));
  }

  // Turn an HTTP error into a friendly string for the UI.
  private getErrorMessage(error: any): string {
    if (error?.error?.message) {
      return error.error.message;
    }

    if (error?.status === 0) {
      return 'Backend is unreachable.';
    }

    return 'Failed to load products. Please try again later.';
  }
}
