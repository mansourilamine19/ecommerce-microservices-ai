export interface Product {
  id: number;
  sku: string;
  name: string;
  description: string;
  price: number;
  category: string;
  imageUrl?: string;
}

export interface OrderLine {
  sku: string;
  productName: string;
  quantity: number;
  unitPrice: number;
}

export type OrderStatus = 'PENDING' | 'CONFIRMED' | 'REJECTED' | 'CANCELLED';

export interface Order {
  id: number;
  status: OrderStatus;
  statusReason?: string;
  total: number;
  createdAt: string;
  lines: OrderLine[];
}

export interface CartItem {
  product: Product;
  quantity: number;
}

export interface CartSuggestion {
  sku: string;
  quantity: number;
  reason: string;
}

export interface ChatMessage {
  role: 'user' | 'assistant';
  text: string;
  suggestions?: CartSuggestion[];
}

export interface ChatResponse {
  reply: string;
  suggestions: CartSuggestion[];
}
