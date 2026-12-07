// Together with `app-context.ts`, this file fills the role that Java/.NET collapse
// into a single `ExecutionResultContext`. Here the split is deliberate:
// `scenario-context.ts` holds Given-stage scenario data (products, coupons, orders, etc.),
// and `app-context.ts` holds the active channel and driver registry.

import type { OrderStatus } from '../../../common/domain/OrderStatus.js';
import { DEFAULTS } from './defaults.js';

export interface ClockConfig {
  time: string;
}

export interface ProductConfig {
  sku: string;
  price: string;
  /** Unset → the ERP driver's default. */
  title?: string;
  description?: string;
  category?: string;
  brand?: string;
  imageUrl?: string;
}

export interface PromotionConfig {
  promotionActive: boolean;
  discount: string;
}

export interface CouponConfig {
  code: string;
  discountRate: string;
  validFrom?: string;
  validTo?: string;
  usageLimit?: number | string;
}

export interface CountryConfig {
  country: string;
  taxRate: string;
  /** The code is used as it is, never resolved as an alias (checkout's and the profile's US, DE or GB). */
  literal?: boolean;
}

export interface OrderConfig {
  sku: string;
  quantity: string;
  country: string;
  couponCode: string | null;
  /** Alias of the Idempotency-Key the order is placed with; undefined means no key. */
  idempotencyKey?: string;
  status: OrderStatus;
  orderNumber?: string;
  /** When the order is placed (ISO-8601): the clock is set to it just before; undefined leaves the clock as it is. */
  placedAt?: string;
}

/** A shipping address as the scenario states it; its country is an alias, resolved like an order's country. */
export interface ShippingAddressConfig {
  firstName: string;
  lastName: string;
  street: string;
  postalCode: string;
  city: string;
  country: string;
}

export interface ProfileConfig {
  firstName: string;
  lastName: string;
  street: string;
  postalCode: string;
  city: string;
  country: string;
}

export class ScenarioContext {
  clockConfig: ClockConfig | null = null;
  productConfigs: ProductConfig[] = [];
  /** Each given().products() call stages one ERP product list. */
  productListConfigs: ProductConfig[][] = [];
  couponConfigs: CouponConfig[] = [];
  countryConfigs: CountryConfig[] = [];
  orderConfigs: OrderConfig[] = [];
  profileConfigs: ProfileConfig[] = [];
  hasExplicitProduct = false;
  promotionConfig: PromotionConfig = { promotionActive: DEFAULTS.PROMOTION_ACTIVE, discount: DEFAULTS.PROMOTION_DISCOUNT };
  hasExplicitPromotion = false;
  /** When set, every ERP call fails, whatever products or promotion are staged. */
  erpUnavailable = false;
  /** When set, every ERP call answers only after the system's outbound timeout, whatever is staged. */
  erpSlow = false;
  constructor(private readonly onExecuted?: () => void) {}

  /** Signals that the scenario's action has been initiated (called from each When-step's `then()`). */
  markExecuted(): void {
    this.onExecuted?.();
  }
}
