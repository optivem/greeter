import { HealthController } from './controllers/HealthController.js';
import { OrderController } from './controllers/OrderController.js';
import { CouponController } from './controllers/CouponController.js';
import { ProfileController } from './controllers/ProfileController.js';
import { ProductController } from './controllers/ProductController.js';

export class MyGreeterApiClient {
  private readonly healthController: HealthController;
  private readonly orderController: OrderController;
  private readonly couponController: CouponController;
  private readonly profileController: ProfileController;
  private readonly productController: ProductController;

  constructor(baseUrl: string) {
    this.healthController = new HealthController(baseUrl);
    this.orderController = new OrderController(baseUrl);
    this.couponController = new CouponController(baseUrl);
    this.profileController = new ProfileController(baseUrl);
    this.productController = new ProductController(baseUrl);
  }

  health(): HealthController {
    return this.healthController;
  }

  orders(): OrderController {
    return this.orderController;
  }

  coupons(): CouponController {
    return this.couponController;
  }

  profile(): ProfileController {
    return this.profileController;
  }

  products(): ProductController {
    return this.productController;
  }
}
