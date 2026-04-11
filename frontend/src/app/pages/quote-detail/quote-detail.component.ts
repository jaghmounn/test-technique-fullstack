import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, ActivatedRoute } from '@angular/router';
import { QuoteService } from '../../services/quote.service';
import { QuoteResponse } from '../../models/quote.model';

/**
 * Component for displaying the details of a single quote
 *
 * TODO: Candidate must implement the following:
 * 1. Get quote ID from route parameters (hint: this.route.snapshot.paramMap.get('id'))
 *
 * 2. Load quote details from QuoteService.getQuote(id)
 *
 * 3. Display complete quote information:
 *    - Client details (name, age)
 *    - Insurance details (product, zone)
 *    - Pricing breakdown (base price, applied rules, final price)
 *
 * 4. Handle loading state while fetching data
 *
 * 5. Handle error state if quote cannot be loaded
 */
@Component({
  selector: 'app-quote-detail',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './quote-detail.component.html',
  styleUrl: './quote-detail.component.css'
})
export class QuoteDetailComponent implements OnInit {

  // Holds the quote returned from the backend
  // It is null until the data is successfully fetched
  quote: QuoteResponse | null = null;

  // Used to show a loading indicator while waiting for the API response
  loading = false;

  // Contains an error message if something goes wrong during loading
  errorMessage: string | null = null;

  constructor(
    private quoteService: QuoteService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {

    // Start loading state as soon as the component initializes
    this.loading = true;

    // TODO: Get quote ID from route parameters
    // Retrieve the quote id from the URL (example: /quotes/3)
    const idParam = this.route.snapshot.paramMap.get('id');

    // Validate that the id exists in the route
    if (!idParam) {
      this.errorMessage = 'Quote ID is missing from the URL.';
      this.loading = false;
      return;
    }

    // Convert the id to number because route params are strings
    const quoteId = Number(idParam);

    // TODO: Load quote from QuoteService
    // Call the backend service to retrieve the quote details
    this.quoteService.getQuote(quoteId).subscribe({

      // When the API call succeeds
      next: (response) => {
        this.quote = response;   // store the quote so the template can display it
        this.loading = false;    // stop loading indicator
      },

      // If an error occurs (for example quote not found or server error)
      error: (error) => {
        console.error('Error loading quote:', error);

        this.errorMessage = 'Unable to load quote details. Please try again.';
        this.loading = false;
      }

    });

    // TODO: Handle loading and error states
    // Loading is handled with the "loading" flag
    // Errors are stored in "errorMessage" and can be displayed in the template
  }
}