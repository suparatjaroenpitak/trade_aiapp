using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using AiTradeApp.Api.DTOs;
using AiTradeApp.Api.Services;

namespace AiTradeApp.Api.Controllers;

[ApiController]
[Route("api/dashboard")]
public class DashboardController : ControllerBase
{
    private readonly IMarketService _marketService;

    public DashboardController(IMarketService marketService)
    {
        _marketService = marketService;
    }

    [HttpGet("summary")]
    public async Task<ActionResult<DashboardResponse>> GetDashboardSummary()
    {
        var response = new DashboardResponse
        {
            TopMovers = await _marketService.GetTopMoversAsync(),
            FearGreed = await _marketService.GetFearGreedAsync(),
            MarketSummary = await _marketService.GetMarketSummaryAsync(),
            News = await _marketService.GetLatestNewsAsync(),
            Portfolio = null,
            AiRecommendation = null,
        };

        return Ok(response);
    }

    [HttpGet("movers")]
    public async Task<ActionResult<List<MoverDto>>> GetTopMovers([FromQuery] int limit = 10)
    {
        return Ok(await _marketService.GetTopMoversAsync(limit));
    }

    [HttpGet("fear-greed")]
    public async Task<ActionResult<FearGreedDto>> GetFearGreed()
    {
        return Ok(await _marketService.GetFearGreedAsync());
    }

    [HttpGet("news")]
    public async Task<ActionResult<List<NewsItemDto>>> GetNews([FromQuery] int limit = 10)
    {
        return Ok(await _marketService.GetLatestNewsAsync(limit));
    }
}
