export type Restaurant = {
  id: number;
  name: string;
  city?: string;
  address?: string;
  phone?: string;
  tables?: DiningTable[];
};

export type DiningTable = {
  id: number;
  tableNumber?: string;
  capacity: number;
};

export type Reservation = {
  id: number;
  restaurantId: number;
  tableId: number;
  customerId: number;
  reservationDate: string;
  startTime: string;
  status?: string;
  guestCount?: number;
};

export type AuthResponse = {
  token: string;
  username?: string;
  role?: string;
  customerId?: number;
};

export type LoginRequest = {
  username: string;
  password: string;
};

export type RegisterRequest = {
  username: string;
  password: string;
  fullName: string;
  email: string;
  phone?: string;
  role?: string;
};

export type CreateReservationRequest = {
  restaurantId: number;
  tableId: number;
  customerId: number;
  reservationDate: string; // yyyy-MM-dd
  startTime: string; // HH:mm
  guestCount: number;
};

