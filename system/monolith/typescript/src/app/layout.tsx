import type { Metadata } from "next";
import { cookies } from "next/headers";
import { StorefrontProviders } from "@/components/StorefrontProviders";
import { CART_COOKIE, parseCart } from "@/lib/storefront/cart-cookie";
import { loadCatalog } from "@/lib/storefront/catalog-server";

/**
 * Bootstrap and Manrope (self-hosted copies in public/lib/), the Market tokens, the store shell, then the page
 * styles.
 */
const MARKET_STYLESHEETS = [
  "/lib/bootstrap/css/bootstrap.min.css",
  "/lib/fontsource-manrope/wght.css",
  "/css/market.css",
  "/css/storefront.css",
  "/css/pages-shop.css",
  "/css/pages-orders.css",
  "/css/pages-account.css",
];

export const metadata: Metadata = {
  title: "MyGreeter",
  description: "MyGreeter application",
};

export default async function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  const cookieStore = await cookies();
  // The header shows the catalog's categories on every page; an unavailable ERP leaves them out.
  const catalog = await loadCatalog();
  const cart = parseCart(cookieStore.get(CART_COOKIE)?.value);

  return (
    <html lang="en">
      <head>
        {/*
          The Market theme (docs/design/home-redesign/) re-themes Bootstrap through its CSS variables, so it must
          load after Bootstrap. Plain <link>s keep that order (Next's bundled CSS would be emitted before them);
          the files live in public/ and the middleware lets these static folders through.
        */}
        {MARKET_STYLESHEETS.map((href) => (
          <link key={href} href={href} rel="stylesheet" />
        ))}
      </head>
      <body>
        <StorefrontProviders products={catalog.products} catalogUnavailable={catalog.unavailable} cart={cart}>
          {children}
        </StorefrontProviders>
        <script
          src="/lib/bootstrap/js/bootstrap.bundle.min.js"
          async
        />
      </body>
    </html>
  );
}
