import { useTranslation } from 'react-i18next';
import { NavLink } from 'react-router-dom';

/** The side navigation of the account area (storefront-ux §8): every page is public, so one list serves all. */
export function AccountNav() {
  const { t } = useTranslation();
  const linkClass = ({ isActive }: { isActive: boolean }) => `list-group-item list-group-item-action${isActive ? ' active' : ''}`;

  return (
    <nav className="account-nav mb-4" aria-label={t('accountNav.account')}>
      <h2 className="account-nav-heading">{t('accountNav.account')}</h2>
      <div className="list-group">
        <NavLink className={linkClass} to="/order-history">
          {t('accountNav.allOrders')}
        </NavLink>
        <NavLink className={linkClass} to="/admin-coupons">
          {t('accountNav.coupons')}
        </NavLink>
        <NavLink className={linkClass} to="/account">
          {t('accountNav.profileAddress')}
        </NavLink>
        <NavLink className={linkClass} to="/new-order">
          {t('accountNav.quickOrder')}
        </NavLink>
      </div>
    </nav>
  );
}
