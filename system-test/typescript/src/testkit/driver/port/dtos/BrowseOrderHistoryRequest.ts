/** `followUp`: after browsing, clear the order number (UI only). */
export const RESET_FILTERS = 'reset-filters';

export interface BrowseOrderHistoryRequest {
  orderNumber: string;
  page?: string | null;
  size?: string | null;
  /** What the user does after browsing: RESET_FILTERS, or nothing (unset). UI only. */
  followUp?: string | null;
}
