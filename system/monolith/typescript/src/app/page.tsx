import { GREETING_PAGE_HTML } from "./greeting-page";

export default function GreetingPage() {
  return <div id="page-content" dangerouslySetInnerHTML={{ __html: GREETING_PAGE_HTML }} />;
}
