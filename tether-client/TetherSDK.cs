using System;
using System.Collections.Generic;
using System.Net.Http;
using System.Text;
using System.Threading.Tasks;
using System.Security.Cryptography;
using Newtonsoft.Json;
using Newtonsoft.Json.Linq;

namespace TetherClient
{
    public class TetherSDK
    {
        private readonly string _baseUrl;
        private readonly string _apiKey;
        private string _playerToken;
        private readonly HttpClient _client;

        // Matches the Java backend TEST_KEY
        private const string AES_KEY = "12345678901234567890123456789012";

        public TetherSDK(string baseUrl, string apiKey)
        {
            _baseUrl = baseUrl.TrimEnd('/');
            _apiKey = apiKey;
            _client = new HttpClient();
        }

        public async Task<bool> AuthenticateAsync(string steamTicket, string hardwareId)
        {
            var url = $"{_baseUrl}/api/client/auth/steam";
            var body = new
            {
                ticket = steamTicket,
                hardwareId = hardwareId
            };

            var json = JsonConvert.SerializeObject(body);
            var content = new StringContent(json, Encoding.UTF8, "application/json");

            try 
            {
                var response = await _client.PostAsync(url, content);
                if (response.IsSuccessStatusCode)
                {
                    var responseString = await response.Content.ReadAsStringAsync();
                    var jsonObj = JObject.Parse(responseString);
                    if (jsonObj["success"].Value<bool>())
                    {
                        _playerToken = jsonObj["data"].Value<string>();
                        Console.WriteLine($"[SDK] Authenticated. Token: {_playerToken}");
                        return true;
                    }
                }
                Console.WriteLine($"[SDK] Auth Failed: {response.StatusCode}");
                return false;
            }
            catch (Exception ex)
            {
                Console.WriteLine($"[SDK] Auth Error: {ex.Message}");
                return false;
            }
        }

        public async Task<JToken> GetGameConfigAsync(string key)
        {
            // Note: We authenticate for config mainly via API Key (Game Level), 
            // but requirements said "Client Fetch ... Secured by API Key".
            // Phase 2 added "X-API-KEY" header requirement.
            
            var url = $"{_baseUrl}/api/client/config";

            var request = new HttpRequestMessage(HttpMethod.Get, url);
            request.Headers.Add("X-API-KEY", _apiKey);
            if (!string.IsNullOrEmpty(_playerToken))
            {
                request.Headers.Add("Authorization", $"Bearer {_playerToken}"); // Backend doesn't strictly check this for config yet, but good practice
            }

            try
            {
                var response = await _client.SendAsync(request);
                if (response.IsSuccessStatusCode)
                {
                    var responseString = await response.Content.ReadAsStringAsync();
                    var jsonObj = JObject.Parse(responseString);
                    var configs = jsonObj["data"] as JArray;
                    
                    // Client-side filtering for MVP since backend returns list
                    foreach (var config in configs)
                    {
                        if (config["key"].Value<string>() == key)
                        {
                            return config["value"];
                        }
                    }
                }
                Console.WriteLine($"[SDK] GetConfig Failed: {response.StatusCode}");
            }
             catch (Exception ex)
            {
                Console.WriteLine($"[SDK] GetConfig Error: {ex.Message}");
            }
            return null;
        }

        public async Task<string> GetDecryptedAssetAsync(string assetId)
        {
            var url = $"{_baseUrl}/api/client/assets/{assetId}";
            var request = new HttpRequestMessage(HttpMethod.Get, url);
            request.Headers.Add("X-API-KEY", _apiKey);
            request.Headers.Add("X-PLAYER-TOKEN", _playerToken); // SecurityRequirement

            try
            {
                var response = await _client.SendAsync(request);
                if (response.IsSuccessStatusCode)
                {
                    var responseString = await response.Content.ReadAsStringAsync();
                    var jsonObj = JObject.Parse(responseString);
                    var encryptedPayload = jsonObj["data"].Value<string>();
                    
                    Console.WriteLine($"[SDK] Encrypted Payload received: {encryptedPayload.Substring(0, Math.Min(20, encryptedPayload.Length))}...");
                    return Decrypt(encryptedPayload);
                }
                else
                {
                     var responseString = await response.Content.ReadAsStringAsync();
                     Console.WriteLine($"[SDK] GetAsset Failed: {response.StatusCode} - {responseString}");
                }
            }
            catch (Exception ex)
            {
                Console.WriteLine($"[SDK] GetAsset Error: {ex.Message}");
            }
            return null;
        }

        private string Decrypt(string cipherText)
        {
            byte[] cipherBytes = Convert.FromBase64String(cipherText);
            using (Aes aes = Aes.Create())
            {
                aes.Key = Encoding.UTF8.GetBytes(AES_KEY);
                aes.Mode = CipherMode.ECB; // Matching Java default
                aes.Padding = PaddingMode.PKCS7;

                ICryptoTransform decryptor = aes.CreateDecryptor(aes.Key, null);
                byte[] val = decryptor.TransformFinalBlock(cipherBytes, 0, cipherBytes.Length);
                return Encoding.UTF8.GetString(val);
            }
        }
    }
}
