// Set dummy API keys BEFORE any source modules are loaded
// Prevents crash when modules initialize API clients at top-level
process.env.OPENAI_API_KEY = process.env.OPENAI_API_KEY || "dummy-test-key";
