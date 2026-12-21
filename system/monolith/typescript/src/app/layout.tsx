import type { Metadata } from "next";
import Link from "next/link";

/**
 * Bootstrap and Manrope (self-hosted copies in public/lib/), the Market tokens, then the greeter page styles.
 */
const MARKET_STYLESHEETS = [
  "/lib/bootstrap/css/bootstrap.min.css",
  "/lib/fontsource-manrope/wght.css",
  "/css/market.css",
  "/css/greeter.css",
];

export const metadata: Metadata = {
  // optivem-sample:begin
  title: "Greeting · MyGreeter",
  // optivem-sample:end
  description: "MyGreeter application",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <head>
        {/*
          The Market theme re-themes Bootstrap through its CSS variables, so it must load after Bootstrap. Plain
          <link>s keep that order (Next's bundled CSS would be emitted before them); the files live in public/.
        */}
        {MARKET_STYLESHEETS.map((href) => (
          <link key={href} href={href} rel="stylesheet" />
        ))}
      </head>
      <body>
        <div className="d-flex flex-column min-vh-100">
          <header className="greeter-header">
            <div className="container py-3">
              <Link className="greeter-logo" href="/">
                MyGreeter<span className="greeter-logo-mark" aria-hidden="true">.</span>
              </Link>
            </div>
          </header>

          <main className="container py-4 flex-grow-1">{children}</main>

          <footer className="greeter-footer">
            <div className="container py-4">
              <p className="mb-0">© Valentina Jemuović, Optivem</p>
            </div>
          </footer>
        </div>
        <script src="/lib/bootstrap/js/bootstrap.bundle.min.js" async />
      </body>
    </html>
  );
}
