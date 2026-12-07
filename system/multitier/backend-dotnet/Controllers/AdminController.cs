using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MyCompany.MyGreeter.Backend.Api.Security;
using MyCompany.MyGreeter.Backend.Core.Services;

namespace MyCompany.MyGreeter.Backend.Controllers;

[ApiController]
[Authorize(Roles = Roles.Admin)]
[Route("api/admin")]
public class AdminController : ControllerBase
{
    private readonly OrderService _orderService;

    public AdminController(OrderService orderService)
    {
        _orderService = orderService;
    }

    [HttpPost("recall/{sku}")]
    public async Task<IActionResult> RecallSku(string sku)
    {
        var response = await _orderService.RecallSkuAsync(sku);
        return Ok(response);
    }

    /// <summary>The usernames that have placed an order, distinct, A to Z (UC-011 customer filter).</summary>
    [HttpGet("customers")]
    public async Task<ActionResult<List<string>>> BrowseCustomers()
    {
        return Ok(await _orderService.BrowseCustomersAsync());
    }
}
