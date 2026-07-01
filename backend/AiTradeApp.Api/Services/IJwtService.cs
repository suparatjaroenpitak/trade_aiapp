using AiTradeApp.Api.Models;

namespace AiTradeApp.Api.Services;

public interface IJwtService
{
    (string accessToken, DateTime expiresAt) GenerateAccessToken(User user);
    string GenerateRefreshToken();
    Guid? ValidateRefreshToken(string refreshToken);
}
