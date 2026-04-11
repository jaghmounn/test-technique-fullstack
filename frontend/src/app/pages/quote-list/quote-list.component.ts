import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { QuoteService } from '../../services/quote.service';
import { ProductService } from '../../services/product.service';
import { QuoteResponse } from '../../models/quote.model';
import { Product } from '../../models/product.model';


@Component({
  selector: 'app-quote-list',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './quote-list.component.html',
  styleUrl: './quote-list.component.css'
})
export class QuoteListComponent implements OnInit {
  quotes: QuoteResponse[] = [];
  filteredQuotes: QuoteResponse[] = [];
  products: Product[] = [];
  loading = false;
  errorMessage: string | null = null;

  // Filter state
  selectedProductId: number | null = null;
  minPrice: number | null = null;

  // Sort state
  sortField: 'date' | 'price' = 'date';
  sortDirection: 'asc' | 'desc' = 'desc';

  constructor(
    private quoteService: QuoteService,
    private productService: ProductService,
    private router: Router
  ) {}

  ngOnInit(): void {
    // Initial loading sequence
    // First load products for dropdown, then quotes
    this.loadProducts();
    this.loadQuotes();
  }

  
    // Load all quotes from backend
    // Keeps UI reactive with loading + error handling

  private loadQuotes(filters: any = null): void {
    this.loading = true;
    this.errorMessage = null;

    this.quoteService.getQuotes(filters).subscribe({
      next: (data: QuoteResponse[]) => {
        this.quotes = data;
        this.filteredQuotes = [...data];

        // Apply current sorting after loading
        this.sortQuotes();

        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading quotes:', err);
        this.errorMessage = 'Failed to load quotes. Please try again later.';
        this.loading = false;
      }
    });
  }

  
    // Load products for filter dropdown
   
  private loadProducts(): void {
    this.productService.getProducts().subscribe({
      next: (data: Product[]) => {
        this.products = data;
      },
      error: (err) => {
        console.error('Error loading products:', err);
        // Not blocking UI, just log error
      }
    });
  }

   // Apply filters to the quotes
  applyFilters(): void {
    // Build dynamic filter object (only send defined values)
    const filters: any = {};

    if (this.selectedProductId !== null) {
      filters.productId = this.selectedProductId;
    }

    if (this.minPrice !== null) {
      filters.minPrice = this.minPrice;
    }

    // Small UX improvement: reset page state
    this.loading = true;
    this.errorMessage = null;

    this.quoteService.getQuotes(filters).subscribe({
      next: (data: QuoteResponse[]) => {
        this.filteredQuotes = data;
        this.sortQuotes();
        this.loading = false;
      },
      error: (err) => {
        console.error('Filter error:', err);
        this.errorMessage = 'Failed to apply filters.';
        this.loading = false;
      }
    });
  }

  
   // Reset all filters and reload all quotes
   
  resetFilters(): void {
    this.selectedProductId = null;
    this.minPrice = null;

    // Reload everything fresh
    this.loadQuotes();
  }

  
   // Toggle sort direction or change sort field
   
  changeSortField(field: 'date' | 'price'): void {
    if (this.sortField === field) {
      this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortField = field;
      this.sortDirection = 'asc';
    }
    this.sortQuotes();
  }

   // Sort filteredQuotes in memory
  
  private sortQuotes(): void {
    const direction = this.sortDirection === 'asc' ? 1 : -1;

    this.filteredQuotes.sort((a, b) => {
      if (this.sortField === 'date') {
        const dateA = new Date(a.createdAt).getTime();
        const dateB = new Date(b.createdAt).getTime();
        return (dateA - dateB) * direction;
      }

      if (this.sortField === 'price') {
        return (a.finalPrice - b.finalPrice) * direction;
      }

      return 0;
    });
  }

  // Navigate to quote detail page
   
  viewQuote(id: number): void {
    // Clean navigation to detail page
    this.router.navigate(['/quotes', id]);
  }
}