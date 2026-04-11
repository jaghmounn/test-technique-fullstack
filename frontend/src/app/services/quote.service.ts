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
  private readonly endpoint = '/quotes';

  constructor(private http: HttpClient) {}
  
  // create quote
  createQuote(request: QuoteRequest): Observable<QuoteResponse> {
    return this.http
      .post<QuoteResponse>(`${this.apiUrl}${this.endpoint}`, request)
      .pipe(catchError(this.handleError));
  }
  
  // get quote by ID
  getQuote(id: number): Observable<QuoteResponse> {
    return this.http
      .get<QuoteResponse>(`${this.apiUrl}${this.endpoint}/${id}`)
      .pipe(catchError(this.handleError));
  }
   
  // get quote with filters
  getQuotes(filters?: { productId?: number; minPrice?: number }): Observable<QuoteResponse[]> {
    const params = this.buildQueryParams(filters);

    return this.http
      .get<QuoteResponse[]>(`${this.apiUrl}${this.endpoint}`, { params })
      .pipe(catchError(this.handleError));
  }


  private buildQueryParams(filters?: { productId?: number; minPrice?: number }): HttpParams {
    let params = new HttpParams();

    if (!filters) {
      return params;
    }

    if (filters.productId !== undefined) {
      params = params.set('productId', String(filters.productId));
    }

    if (filters.minPrice !== undefined) {
      params = params.set('minPrice', String(filters.minPrice));
    }

    return params;
  }

  // Handle HTTP ERRORS
  private handleError(error: any): Observable<never> {
    console.error('Quote service error:', error);

    const message = this.getErrorMessage(error);
    return throwError(() => new Error(message));
  }

  private getErrorMessage(error: any): string {
    if (error?.error?.message) {
      return error.error.message;
    }

    if (error?.status === 0) {
      return 'Cannot connect to server.';
    }

    if (error?.status >= 500) {
      return 'Server error occurred.';
    }

    if (error?.status === 400) {
      return 'Invalid request.';
    }

    return 'Failed to process quote. Please try again later.';
  }
}
