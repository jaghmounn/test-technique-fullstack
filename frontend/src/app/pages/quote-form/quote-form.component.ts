import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { QuoteService } from '../../services/quote.service';
import { ProductService } from '../../services/product.service';
import { Product } from '../../models/product.model';
import { Subject, takeUntil } from 'rxjs';

/**
 * Available zones with their codes (must match backend data.sql)
 */
const ZONES = [
  { code: 'TUN', name: 'Grand Tunis' },
  { code: 'SFX', name: 'Sfax' },
  { code: 'SOU', name: 'Sousse' }
];

/**
 * Component for creating a new quote
 *
 * TODO: Candidate must implement the following:
 * 1. Load products from ProductService on init and populate the product dropdown
 *
 * 2. Implement form submission in onSubmit():
 *    - Validate form before submission
 *    - Build a QuoteRequest from form values
 *    - Call QuoteService.createQuote()
 *    - Show success/error message
 *    - Navigate to quote detail page on success
 *
 * 3. Handle loading state while API request is in progress
 */
@Component({
  selector: 'app-quote-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './quote-form.component.html',
  styleUrl: './quote-form.component.css'
})
export class QuoteFormComponent implements OnInit, OnDestroy {
  form: FormGroup;
  products: Product[] = [];
  zones = ZONES;

  loading = false;
  submitted = false;

  errorMessage: string | null = null;
  successMessage: string | null = null;

  /**
   * Used to properly unsubscribe from observables (prevents memory leaks)
   */
  private destroy$ = new Subject<void>();

  constructor(
    private fb: FormBuilder,
    private quoteService: QuoteService,
    private productService: ProductService,
    private router: Router
  ) {
    this.form = this.fb.group({
      customerName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
      email: ['', [Validators.required, Validators.email]],
      phone: ['', [Validators.required]],
      productId: ['', [Validators.required]],
      zone: ['', [Validators.required]],
      age: ['', [Validators.required, Validators.min(18), Validators.max(100)]],
      insuredAmount: ['', [Validators.required, Validators.min(1000)]],
      startDate: ['', [Validators.required]],
      duration: ['', [Validators.required, Validators.min(1)]]
    });
  }

  ngOnInit(): void {
    // 1. Load products from ProductService
    // 2. Subscribe and populate this.products array
    // 3. Handle errors

    this.productService.getProducts()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => {
          this.products = data;
        },
        error: (err) => {
          console.error('Failed to load products', err);
          this.errorMessage = 'Unable to load products. Please try again later.';
        }
      });
  }

  /**
   * Submit the form
   *
   * 1. Check if form is valid (mark all fields as touched if invalid)
   * 2. Set this.submitted = true (for validation feedback)
   * 3. If invalid, return
   * 4. Set this.loading = true
   * 5. Call this.quoteService.createQuote(this.form.value)
   * 6. On success:
   *    - Show success message
   *    - Navigate to quote detail: this.router.navigate(['/quotes', response.id])
   * 7. On error:
   *    - Show error message
   *    - Set this.loading = false
   * 8. Unsubscribe properly (use takeUntilDestroyed or unsubscribe)
   */
  onSubmit(): void {
    this.submitted = true;
    this.errorMessage = null;
    this.successMessage = null;

    // 1. Validate form
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    // 2. Start loading
    this.loading = true;

    // 3. Build request manually (clean contract with backend)
    const request = {
      clientName: this.form.value.customerName,
      productId: Number(this.form.value.productId),
      zoneCode: this.form.value.zone,
      clientAge: Number(this.form.value.age)
    };

    // 4. Call backend
    this.quoteService.createQuote(request)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (response) => {
          this.loading = false;
          this.successMessage = 'Quote created successfully!';

          // Navigate to quote details page
          this.router.navigate(['/quotes', response.quoteId]);
        },
        error: (err) => {
          console.error('Quote creation failed', err);
          this.errorMessage = 'Failed to create quote. Please try again.';
          this.loading = false;
        }
      });
  }

  /**
   * Cleanup subscriptions when component is destroyed
   */
  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  /**
   * Check if a form field has an error (provided helper)
   */
  hasError(fieldName: string, errorType: string): boolean {
    const field = this.form.get(fieldName);
    return !!(field && field.hasError(errorType) && (field.dirty || field.touched || this.submitted));
  }

  /**
   * Check if a form field is invalid (provided helper)
   */
  isFieldInvalid(fieldName: string): boolean {
    const field = this.form.get(fieldName);
    return !!(field && field.invalid && (field.dirty || field.touched || this.submitted));
  }

  /**
   * Get error message for a field (provided helper)
   */
  getErrorMessage(fieldName: string): string {
    const field = this.form.get(fieldName);
    if (!field || !field.errors) return '';

    if (field.hasError('required')) return `This field is required`;
    if (field.hasError('email')) return `Enter a valid email address`;
    if (field.hasError('minlength')) return `Minimum ${field.errors['minlength'].requiredLength} characters`;
    if (field.hasError('min')) return `Minimum value is ${field.errors['min'].min}`;
    if (field.hasError('max')) return `Maximum value is ${field.errors['max'].max}`;

    return 'Invalid input';
  }
}