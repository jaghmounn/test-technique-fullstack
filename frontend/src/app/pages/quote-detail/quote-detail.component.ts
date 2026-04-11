import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, ActivatedRoute } from '@angular/router';
import { QuoteService } from '../../services/quote.service';
import { QuoteResponse } from '../../models/quote.model';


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

    //  Get quote ID from route parameters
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

    //  Load quote from QuoteService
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

  
  }
}