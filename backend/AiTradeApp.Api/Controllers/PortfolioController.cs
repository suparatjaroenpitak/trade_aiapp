using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using AiTradeApp.Api.DTOs;
using AiTradeApp.Api.Services;

namespace AiTradeApp.Api.Controllers;

[ApiController]
[Route("api/portfolio")]
public class PortfolioController : ControllerBase
{
    private readonly ITradeService _tradeService;

    public PortfolioController(ITradeService tradeService)
    {
        _tradeService = tradeService;
    }

    [HttpGet("summary")]
    public async Task<ActionResult<PortfolioSummaryDto>> GetPortfolio()
    {
        var userId = this.GetUserId();
        if (userId == null)
            return Unauthorized(new { message = "User not authenticated" });

        var portfolio = await _tradeService.GetPortfolioAsync(userId.Value);
        return Ok(portfolio);
    }
}
