export interface BrowseOrderHistoryOrderItem {
  orderNumber: string;
  orderTimestamp: string;
  sku: string;
  country: string;
  quantity: number;
  totalPrice: string;
  status: string;
  appliedCouponCode?: string | null;
  /** UI only: where the order's "View Details" link goes. */
  detailsPath?: string | null;
}

export interface BrowseOrderHistoryResponse {
  orders: BrowseOrderHistoryOrderItem[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  /** UI only: the message the list shows instead of orders, such as "No orders found". */
  message?: string | null;
}
