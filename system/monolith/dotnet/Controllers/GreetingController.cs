using Microsoft.AspNetCore.Mvc;
using MyCompany.MyGreeter.Monolith.Core.Services;

namespace MyCompany.MyGreeter.Monolith.Controllers;

/// <summary>Greeting is public: every route is reachable.</summary>
[ApiController]
[Route("api/greetings")]
public class GreetingController : ControllerBase
{
    private readonly GreetingService _greetingService;

    public GreetingController(GreetingService greetingService)
    {
        _greetingService = greetingService;
    }

    [HttpGet("{userId}")]
    public async Task<IActionResult> Greet(string userId)
    {
        var response = await _greetingService.GreetAsync(userId);
        return Ok(response);
    }
}
