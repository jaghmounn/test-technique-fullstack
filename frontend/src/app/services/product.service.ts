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

  /**
   * Get all available products
   * GET /api/products
   *
   * @returns Observable of array of products
   *
   * TODO: Implement this method
   * - GET from ${this.apiUrl}${this.endpoint}
   * - Handle errors with catchError
   */
  getProducts(): Observable<Product[]> {
    // 1. GET from ${this.apiUrl}/products
    // 2. Handle errors with catchError
    // 3. Return Observable<Product[]>

    return this.http.get<Product[]>(
      `${this.apiUrl}${this.endpoint}`
    ).pipe(
      catchError(this.handleError)
    );
  }

  /**
   * Handle HTTP errors
   *
   * @param error The error object from HttpClient
   * @returns Observable that throws a user-friendly error message
   *
   * TODO: Implement error handling if needed
   */
  private handleError(error: any): Observable<never> {
    console.error('Product service error:', error);

    let message = 'Failed to load products. Please try again later.';

    if (error?.error?.message) {
      message = error.error.message;
    } else if (error.status === 0) {
      message = 'Backend is unreachable.';
    }

    return throwError(() => new Error(message));
  }
}