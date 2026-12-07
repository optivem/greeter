import { ComponentHarness } from '../support/component-harness';

/**
 * Browse order history and view-details flows, including the 404 path for a missing order.
 * Mirrors the Java OrderHistoryComponentTest.
 */
describe('Order History (component)', () => {
  const harness = new ComponentHarness();

  beforeAll(async () => {
    await harness.start();
  }, 120_000);

  afterAll(async () => {
    await harness.stop();
  }, 60_000);

  beforeEach(async () => {
    await harness.resetState();
  });

  const placeOrder = async (): Promise<string> => {
    harness.returnsTime('2026-03-10T12:00:00Z');
    harness.returnsProduct('BOOK-123', 10.0);
    harness.returnsPromotion(false, 1.0);
    harness.returnsTaxRate('US', 0.1);

    const placed = await harness
      .api()
      .post('/api/orders')
      .send({ sku: 'BOOK-123', quantity: 2, country: 'US' });
    expect(placed.status).toBe(201);
    return (placed.body as { orderNumber: string }).orderNumber;
  };

  it('browse returns placed orders', async () => {
    const orderNumber = await placeOrder();

    const response = await harness.api().get('/api/orders');

    expect(response.status).toBe(200);
    const body = response.body as { orders: { orderNumber: string }[] };
    const orderNumbers = body.orders.map((o) => o.orderNumber);
    expect(orderNumbers).toContain(orderNumber);
  });

  it('shows the customer who placed each order', async () => {
    const orderNumber = await placeOrder();

    const response = await harness.api().get('/api/orders');

    const body = response.body as {
      orders: { orderNumber: string; customer: string }[];
    };
    expect(
      body.orders.find((o) => o.orderNumber === orderNumber)?.customer,
    ).toBe('public');
  });

  it('views and cancels a placed order', async () => {
    const orderNumber = await placeOrder();

    const viewed = await harness.api().get(`/api/orders/${orderNumber}`);
    expect(viewed.status).toBe(200);
    const cancelled = await harness
      .api()
      .post(`/api/orders/${orderNumber}/cancel`);
    expect(cancelled.status).toBe(204);
  });

  it('view missing order returns Not Found', async () => {
    const response = await harness.api().get('/api/orders/UNKNOWN');

    expect(response.status).toBe(404);
  });
});
