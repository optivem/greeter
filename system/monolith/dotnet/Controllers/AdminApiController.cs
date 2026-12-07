using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MyCompany.MyGreeter.Monolith.Api.Security;
using MyCompany.MyGreeter.Monolith.Core.Services;

namespace MyCompany.MyGreeter.Monolith.Controllers;

[ApiController]
[Authorize(Roles = Roles.Admin)]
[Route("api/admin")]
public class AdminApiController : ControllerBase
{
    private readonly OrderService _orderService;

    public AdminApiController(OrderService orderService)
    {
        _orderService = orderService;
    }

    /// <summary>The usernames that have placed an order, distinct, A to Z (UC-011 customer filter).</summary>
    [HttpGet("customers")]
    public async Task<ActionResult<List<string>>> BrowseCustomers()
    {
        return Ok(await _orderService.BrowseCustomersAsync());
    }
}
