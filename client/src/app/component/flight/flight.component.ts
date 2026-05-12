import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpService } from '../../../services/http.service';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-flight',
  templateUrl: './flight.component.html',
  styleUrls: ['./flight.component.scss']
})
export class FlightComponent implements OnInit {
  flightForm: FormGroup;
  flights: any[] = [];
  showError = false;
  showMessage = false;
  errorMessage = '';
  successMessage = '';

  constructor(private fb: FormBuilder, private httpService: HttpService, private authService: AuthService) {
    this.flightForm = this.fb.group({
      flight_number: ['', Validators.required],
      flight_name: ['', Validators.required],
      source: ['', Validators.required],
      destination: ['', Validators.required],
      departureDate: ['', Validators.required],
      departureTime: ['', Validators.required],
      arrivalTime: ['', Validators.required],
      totalSeats: [1, [Validators.required, Validators.min(1)]],
      available_seats: [1, [Validators.required, Validators.min(0)]],
      price: [0, [Validators.required, Validators.min(0)]],
      status: ['SCHEDULED', Validators.required],
      seats: this.fb.array([this.createSeat()])
    });
  }

  ngOnInit(): void {
    this.loadFlights();
  }

  createSeat(): FormGroup {
    return this.fb.group({
      seatNumber: ['', Validators.required],
      rowLabel: [''],
      columnNumber: [1, Validators.required],
      price: [0, [Validators.required, Validators.min(0)]],
      isAvailable: [true],
      isXL: [false],
      isBlocked: [false],
      isEmergencyExist: [false]
    });
  }

  get seats(): FormArray {
    return this.flightForm.get('seats') as FormArray;
  }

  addSeat(): void {
    this.seats.push(this.createSeat());
  }

  removeSeat(index: number): void {
    if (this.seats.length > 1) {
      this.seats.removeAt(index);
    }
  }

  loadFlights(): void {
    this.httpService.get('/api/flights').subscribe({
      next: (data: any) => {
        this.flights = data;
      },
      error: () => {
        this.showError = true;
        this.errorMessage = 'Failed to load flights.';
      }
    });
  }

  onSubmit(): void {
    if (this.flightForm.invalid) {
      this.showError = true;
      this.errorMessage = 'Please fill all required fields.';
      return;
    }
    this.httpService.post('/api/flights', this.flightForm.value).subscribe({
      next: () => {
        this.showMessage = true;
        this.successMessage = 'Flight created successfully';
        this.loadFlights();
        this.flightForm.reset();
        this.flightForm.setControl('seats', this.fb.array([this.createSeat()]));
      },
      error: () => {
        this.showError = true;
        this.errorMessage = 'Failed to create flight.';
      }
    });
  }
}
