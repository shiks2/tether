using System;
using System.Threading.Tasks;

namespace TetherClient
{
    class Program
    {
        static async Task Main(string[] args)
        {
            Console.WriteLine("--- Tether Game Client Simulator ---");

            // Configuration (In a real game, these are embedded or fetched)
            string baseUrl = "http://localhost:8080";
            string apiKey = "test-api-key"; // From Phase 1 insert
            string steamTicket = "valid-ticket-123"; // Valid Mock Ticket
            string hwid = "hw-123";

            var sdk = new TetherSDK(baseUrl, apiKey);

            // 1. Authenticate
            Console.WriteLine("\n[1] Authenticating with Steam...");
            bool authSuccess = await sdk.AuthenticateAsync(steamTicket, hwid);
            if (!authSuccess)
            {
                Console.WriteLine("Authentication failed. Exiting.");
                return;
            }

            // 2. Live Ops Config
            Console.WriteLine("\n[2] Fetching Live Config 'enemy_speed'...");
            var config = await sdk.GetGameConfigAsync("enemy_speed");
            if (config != null)
            {
                Console.WriteLine($"[Game] Applied Config: {config}");
            }
            else
            {
                Console.WriteLine("[Game] Config used default (Remote fetch failed or empty).");
            }

            // 3. Asset Streaming (Anti-Piracy)
            Console.WriteLine("\n[3] Streaming Protected Asset 'level_1_data'...");
            var assetContent = await sdk.GetDecryptedAssetAsync("level_1_data");
            if (assetContent != null)
            {
                Console.WriteLine($"[Game] Asset Loaded & Decrypted: {assetContent}");
            }
            else
            {
                Console.WriteLine("[Game] FAILED to load asset. Anti-Piracy Check might have failed.");
            }

            Console.WriteLine("\n--- Simulation Complete ---");
        }
    }
}
