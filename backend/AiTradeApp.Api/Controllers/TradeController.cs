using Microsoft.AspNetCore.Mvc;
using AiTradeApp.Api.DTOs;
using AiTradeApp.Api.Services;

namespace AiTradeApp.Api.Controllers;

[ApiController]
[Route("api/trades")]
public class TradeController : ControllerBase
{
    private readonly ITradeService _tradeService;

    public TradeController(ITradeService tradeService)
    {
        _tradeService = tradeService;
    }

    [HttpGet]
    public async Task<ActionResult<List<TradeDto>>> GetTrades(
        [FromQuery] string? symbol, [FromQuery] string? status)
    {
        var userId = GetUserId();
        if (userId == null)
            return Unauthorized(new { message = "User not authenticated" });

        var trades = await _tradeService.GetTradeHistoryAsync(userId.Value, symbol, status);
        return Ok(trades);
    }

    [HttpPost]
    public async Task<ActionResult<TradeDto>> AddTrade([FromBody] TradeCreateRequest request)
    {
        var userId = GetUserId();
        if (userId == null)
            return Unauthorized(new { message = "User not authenticated" });

        var trade = await _tradeService.AddTradeAsync(userId.Value, request);
        return CreatedAtAction(nameof(GetTrades), new { id = trade.Id }, trade);
    }

    [HttpPost("{id}/close")]
    public async Task<ActionResult> CloseTrade(Guid id, [FromBody] CloseTradeRequest request)
    {
        var userId = GetUserId();
        if (userId == null)
            return Unauthorized();

        var success = await _tradeService.CloseTradeAsync(id, userId.Value, request.ExitPrice);
        if (!success)
            return NotFound(new { message = "Trade not found or already closed" });

        return Ok(new { message = "Trade closed" });
    }
}

public class CloseTradeRequest
{
    public decimal ExitPrice { get; set; }
}

public static class ControllerExtensions
{
    public static Guid? GetUserId(this ControllerBase controller)
    {
        var claim = controller.User.FindFirst(
            System.Security.Claims.ClaimTypes.NameIdentifier);
        if (claim == null) return null;
        return Guid.TryParse(claim.Value, out var id) ? id : null;
    }
}
