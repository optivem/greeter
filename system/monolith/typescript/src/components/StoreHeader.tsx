"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";
import { usePathname, useRouter, useSearchParams } from "next/navigation";
import { categoriesOf } from "@/lib/storefront/catalog-query";
import { Icon } from "./Icon";
import { useCart, useCatalog } from "./StorefrontProviders";

/**
 * The header on every page (storefront-ux §3): utility strip, logo, search (with a category scope), cart,
 * and the category / account nav row. The layout is responsive through CSS only: no element
 * is rendered twice, so the UI drivers' selectors keep matching exactly one element.
 */
export function StoreHeader() {
  const { totalQuantity } = useCart();
  const { products } = useCatalog();
  const pathname = usePathname();
  const searchParams = useSearchParams();
  const router = useRouter();
  const currentQuery = pathname === "/" ? (searchParams.get("q") ?? "") : "";
  const [search, setSearch] = useState(currentQuery);
  const [shownQuery, setShownQuery] = useState(currentQuery);
  // '' searches all categories; the scope only changes when the visitor picks one.
  const [searchCategory, setSearchCategory] = useState("");
  const categories = categoriesOf(products);

  // Follow the address when it changes (back button, "Clear filters"), without an effect.
  if (shownQuery !== currentQuery) {
    setShownQuery(currentQuery);
    setSearch(currentQuery);
  }

  // A plain GET /?q=&category= without JavaScript; with it, a client-side navigation.
  const onSearch = (event: FormEvent) => {
    event.preventDefault();
    const params = new URLSearchParams();
    const term = search.trim();
    if (term) params.set("q", term);
    if (searchCategory) params.set("category", searchCategory);
    const target = params.toString();
    router.push(target ? `/?${target}` : "/");
  };

  return (
    <header className="store-header">
      <div className="store-utility">
        <div className="container store-utility-row">
          <span className="store-utility-item">
            <Icon name="truck" size={14} />
            Free shipping over $1,000
          </span>
          <span className="store-utility-item">
            <Icon name="rotate-ccw" size={14} />
            30-day returns
          </span>
          <span className="store-utility-note">Demo store</span>
        </div>
      </div>
      <div className="store-header-top">
        <div className="container d-flex flex-wrap align-items-center py-3 store-header-row">
          <Link className="store-logo" href="/">
            My<span className="store-logo-mark">Shop</span>
          </Link>
          <form className="store-search" method="get" action="/" role="search" onSubmit={onSearch}>
            {categories.length > 0 && (
              <select
                name="category"
                className="store-search-scope"
                aria-label="Search category"
                value={searchCategory}
                onChange={(e) => setSearchCategory(e.target.value)}
              >
                <option value="">All</option>
                {categories.map((category) => (
                  <option key={category} value={category}>
                    {category}
                  </option>
                ))}
              </select>
            )}
            <input
              type="search"
              name="q"
              className="store-search-input"
              placeholder="Search products…"
              aria-label="Search Products"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            <button type="submit" className="store-search-button" aria-label="Search">
              <Icon name="search" size={20} strokeWidth={2.2} />
            </button>
          </form>
          <div className="store-header-actions d-flex align-items-center gap-3">
            <Link className="store-header-link store-cart" href="/cart">
              <span className="store-cart-icon">
                <Icon name="shopping-cart" size={26} strokeWidth={1.8} />
                <span aria-live="polite">
                  {totalQuantity > 0 && (
                    <span className="badge rounded-pill store-cart-badge" aria-label="Cart Item Count">
                      {totalQuantity}
                    </span>
                  )}
                </span>
              </span>
              <span className="store-cart-label">Cart</span>
            </Link>
          </div>
        </div>
      </div>
      <nav className="store-header-nav" aria-label="Store navigation">
        <div className="container store-nav-row">
          <div className="store-nav-group">
            <Link className="store-nav-link" href="/">
              All products
            </Link>
            {categories.map((category) => (
              <Link key={category} className="store-nav-link" href={`/?category=${encodeURIComponent(category)}`}>
                {category}
              </Link>
            ))}
          </div>
          <div className="store-nav-group store-nav-account">
            <Link className="store-nav-link" href="/new-order">
              Quick order
            </Link>
            <Link className="store-nav-link" href="/order-history">
              All orders
            </Link>
            <Link className="store-nav-link" href="/admin-coupons">
              Admin
            </Link>
          </div>
        </div>
      </nav>
    </header>
  );
}
