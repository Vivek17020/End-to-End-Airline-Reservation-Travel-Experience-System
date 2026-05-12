import { Seat } from "./seat";

export enum FlightStatus {
  SCHEDULED = 'SCHEDULED',
  DELAYED = 'DELAYED',
  CANCELLED = 'CANCELLED',
  ON_TIME = 'ON_TIME'
}

export interface Flights {
  id?: number;
  flight_number: string;
  flight_name?: string;
  source?: string;
  destination?: string;
  departureDate?: string;
  departureTime?: string;
  arrivalTime?: string;
  totalSeats?: number;
  availableSeats?: number;
  isAvailable?: boolean;
  price?: number;
  status?: FlightStatus | string;
  seats?: Seat[];
}
