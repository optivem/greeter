import { useTranslation } from 'react-i18next';
import { Layout } from '../components';
import { OrderHistoryTable } from '../features/orders';
import { useOrders } from '../hooks';

/**
 * Order History page: Admin › All orders (UC-002, UC-011).
 * Filters by order number; it can also filter by the customer who placed the order.
 */
export function OrderHistory() {
  const { t } = useTranslation('account');
  const { orders, filter, setFilter, customer, setCustomer, customers, isLoading, error, refresh } = useOrders('', {
    loadCustomers: true,
  });

  return (
    <Layout
      title={t('breadcrumbs.allOrders')}
      breadcrumbs={[
        { label: t('breadcrumbs.home'), path: '/' },
        { label: t('breadcrumbs.admin') },
        { label: t('breadcrumbs.allOrders') },
      ]}
    >
      <OrderHistoryTable
        orders={orders}
        filter={filter}
        onFilterChange={setFilter}
        customerFilter={{ value: customer, options: customers, onChange: setCustomer }}
        isLoading={isLoading}
        error={error}
        onRefresh={refresh}
      />
    </Layout>
  );
}
