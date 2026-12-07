using Driver.Adapter.Shared.Client.Playwright;

namespace Driver.Adapter.Ui.Client.Pages;

/// <summary>The greeting page: a user id input, a Greet button, and the result as a notification.</summary>
public class GreetingPage : BasePage
{
    private const string UserIdInputSelector = "[aria-label=\"User Id\"]";
    public const string ReadySelector = UserIdInputSelector;
    private const string GreetButtonSelector = "[aria-label=\"Greet\"]";

    public GreetingPage(PageClient pageClient) : base(pageClient)
    {
    }

    public Task InputUserIdAsync(string? userId)
        => PageClient.FillAsync(UserIdInputSelector, userId);

    public Task ClickGreetAsync()
        => PageClient.ClickAsync(GreetButtonSelector);
}
