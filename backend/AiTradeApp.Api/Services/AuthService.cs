using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Options;
using AiTradeApp.Api.Configuration;
using AiTradeApp.Api.Data;
using AiTradeApp.Api.DTOs;
using AiTradeApp.Api.Models;

namespace AiTradeApp.Api.Services;

public class AuthService : IAuthService
{
    private readonly AppDbContext _context;
    private readonly IJwtService _jwtService;
    private readonly JwtSettings _jwtSettings;

    public AuthService(AppDbContext context, IJwtService jwtService, IOptions<JwtSettings> jwtSettings)
    {
        _context = context;
        _jwtService = jwtService;
        _jwtSettings = jwtSettings.Value;
    }

    public async Task<AuthResponse> RegisterAsync(RegisterRequest request)
    {
        if (await _context.Users.AnyAsync(u => u.Email == request.Email))
        {
            return new AuthResponse { Success = false, Message = "Email already registered" };
        }

        if (await _context.Users.AnyAsync(u => u.Username == request.Username))
        {
            return new AuthResponse { Success = false, Message = "Username already taken" };
        }

        var user = new User
        {
            Email = request.Email,
            Username = request.Username,
            PasswordHash = BCrypt.Net.BCrypt.HashPassword(request.Password),
        };

        _context.Users.Add(user);
        await _context.SaveChangesAsync();

        var (accessToken, expiresAt) = _jwtService.GenerateAccessToken(user);
        var refreshToken = await SaveRefreshTokenAsync(user);

        return new AuthResponse
        {
            Success = true,
            Message = "Registration successful",
            AccessToken = accessToken,
            RefreshToken = refreshToken,
            ExpiresAt = expiresAt,
            User = MapToDto(user),
        };
    }

    public async Task<AuthResponse> LoginAsync(LoginRequest request)
    {
        var user = await _context.Users.FirstOrDefaultAsync(u => u.Email == request.Email);
        if (user == null || !BCrypt.Net.BCrypt.Verify(request.Password, user.PasswordHash))
        {
            return new AuthResponse { Success = false, Message = "Invalid email or password" };
        }

        var (accessToken, expiresAt) = _jwtService.GenerateAccessToken(user);
        var refreshToken = await SaveRefreshTokenAsync(user);

        return new AuthResponse
        {
            Success = true,
            Message = "Login successful",
            AccessToken = accessToken,
            RefreshToken = refreshToken,
            ExpiresAt = expiresAt,
            User = MapToDto(user),
        };
    }

    public async Task<AuthResponse> RefreshTokenAsync(RefreshTokenRequest request)
    {
        var storedToken = await _context.RefreshTokens
            .Include(rt => rt.User)
            .FirstOrDefaultAsync(rt => rt.Token == request.RefreshToken);

        if (storedToken == null || !storedToken.IsActive)
        {
            return new AuthResponse { Success = false, Message = "Invalid or expired refresh token" };
        }

        storedToken.IsRevoked = true;
        await _context.SaveChangesAsync();

        var user = storedToken.User;
        var (accessToken, expiresAt) = _jwtService.GenerateAccessToken(user);
        var newRefreshToken = await SaveRefreshTokenAsync(user);

        return new AuthResponse
        {
            Success = true,
            Message = "Token refreshed",
            AccessToken = accessToken,
            RefreshToken = newRefreshToken,
            ExpiresAt = expiresAt,
            User = MapToDto(user),
        };
    }

    private async Task<string> SaveRefreshTokenAsync(User user)
    {
        var token = _jwtService.GenerateRefreshToken();
        var refreshToken = new RefreshToken
        {
            UserId = user.Id,
            Token = token,
            ExpiresAt = DateTime.UtcNow.AddDays(_jwtSettings.RefreshTokenExpiryDays),
        };
        _context.RefreshTokens.Add(refreshToken);
        await _context.SaveChangesAsync();
        return token;
    }

    private static UserDto MapToDto(User user) => new()
    {
        Id = user.Id,
        Email = user.Email,
        Username = user.Username,
        Role = user.Role,
        AvatarUrl = user.AvatarUrl,
        PreferredLanguage = user.PreferredLanguage,
        CreatedAt = user.CreatedAt,
    };
}
