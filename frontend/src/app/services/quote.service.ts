import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { QuoteRequest, QuoteResponse } from '../models/quote.model';

@Injectable({
  providedIn: 'root'
})
export class QuoteService {
  private readonly apiUrl = environment.apiUrl;
  private readonly endpoint = '/api/quotes';

  constructor(private http: HttpClient) {}

  /**
   * Create a new quote
   * POST /api/quotes
   *
   * @param request Quote request data
   * @returns Observable of the created quote response with calculated pricing
   *
   * TODO: Implement this method
   */
  createQuote(request: QuoteRequest): Observable<QuoteResponse> {
    return this.http.post<QuoteResponse>(
      `${this.apiUrl}${this.endpoint}`,
      request
    ).pipe(
      catchError(this.handleError)
    );
  }

  /**
   * Get a single quote by ID
   * GET /api/quotes/:id
   *
   * @param id Quote ID
   * @returns Observable of the quote details
   *
   * TODO: Implement this method
   */
  getQuote(id: number): Observable<QuoteResponse> {
    return this.http.get<QuoteResponse>(
      `${this.apiUrl}${this.endpoint}/${id}`
    ).pipe(
      catchError(this.handleError)
    );
  }

  /**
   * Get all quotes with optional filtering
   * GET /api/quotes?productId=X&minPrice=Y
   *
   * @param filters Optional filter criteria
   * @param filters.productId Filter by product ID
   * @param filters.minPrice Filter by minimum price
   * @returns Observable of array of quotes
   *
   * TODO: Implement this method
   */
  getQuotes(filters?: { productId?: number; minPrice?: number }): Observable<QuoteResponse[]> {
    let params = new HttpParams();

    if (filters?.productId !== undefined) {
      params = params.set('productId', filters.productId);
    }

    if (filters?.minPrice !== undefined) {
      params = params.set('minPrice', filters.minPrice);
    }

    return this.http.get<QuoteResponse[]>(
      `${this.apiUrl}${this.endpoint}`,
      { params }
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
   * TODO: Implement error handling
   * - Log error to console for debugging
   * - Extract error message from backend response or use default
   * - Return Observable error with appropriate message
   */
  private handleError(error: any): Observable<never> {
    console.error('Quote service error:', error);

    let message = 'Failed to process quote. Please try again later.';

    if (error?.error?.message) {
      message = error.error.message;
    } else if (error.status === 0) {
      message = 'Cannot connect to server.';
    } else if (error.status >= 500) {
      message = 'Server error occurred.';
    } else if (error.status === 400) {
      message = 'Invalid request.';
    }

    return throwError(() => new Error(message));
  }
}