using Microsoft.AspNetCore.Mvc.RazorPages;

namespace MyCompany.MyGreeter.Monolith.Pages
{
    /// <summary>The greeting page: a user id input and the result, which the page fetches from <c>/api/greetings/{userId}</c>.</summary>
    public class IndexModel : PageModel
    {
        public void OnGet()
        {
        }
    }
}
