using Microsoft.AspNetCore.Mvc;
using AiTradeApp.Api.DTOs;
using AiTradeApp.Api.Services;

namespace AiTradeApp.Api.Controllers;

[ApiController]
[Route("api/market")]
public class MarketController : ControllerBase
{
    private readonly IMarketService _marketService;
    private readonly IIndicatorService _indicatorService;

    public MarketController(IMarketService marketService, IIndicatorService indicatorService)
    {
        _marketService = marketService;
        _indicatorService = indicatorService;
    }

    [HttpGet("list")]
    public async Task<ActionResult<List<CoinDto>>> GetMarketList(
        [FromQuery] string? sort = "volume",
        [FromQuery] int limit = 50)
    {
        var coins = await _marketService.GetCoinListAsync(limit);
        return Ok(coins);
    }

    [HttpGet("detail/{symbol}")]
    public async Task<ActionResult<MarketDetailDto>> GetMarketDetail(
        string symbol,
        [FromQuery] string interval = "1h",
        [FromQuery] int limit = 100)
    {
        var detail = await _marketService.GetMarketDetailAsync(symbol, interval, limit);
        if (detail == null)
            return NotFound(new { message = "Symbol not found" });

        detail.Indicators = _indicatorService.Calculate(detail.Candles);
        return Ok(detail);
    }

    [HttpGet("klines/{symbol}")]
    public async Task<ActionResult<List<CandlestickDto>>> GetKlines(
        string symbol,
        [FromQuery] string interval = "1h",
        [FromQuery] int limit = 100)
    {
        var candles = await _marketService.GetKlinesAsync(symbol, interval, limit);
        return Ok(candles);
    }

    [HttpGet("indicators/{symbol}")]
    public async Task<ActionResult<IndicatorDto>> GetIndicators(
        string symbol,
        [FromQuery] string interval = "1h",
        [FromQuery] int limit = 100)
    {
        var candles = await _marketService.GetKlinesAsync(symbol, interval, limit);
        var indicators = _indicatorService.Calculate(candles);
        return Ok(indicators);
    }

    [HttpGet("search")]
    public async Task<ActionResult<MarketSearchDto>> Search(
        [FromQuery] string q)
    {
        var results = await _marketService.SearchCoinsAsync(q);
        return Ok(new MarketSearchDto { Query = q, Results = results });
    }
}
