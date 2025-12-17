package com.example.mala3radab.connectsupabase

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.Realtime
import io.ktor.client.engine.cio.CIO  // ← เพิ่มบรรทัดนี้


val supabase = createSupabaseClient(
    supabaseUrl = "https://swgrtbjxtwrsxrgfghha.supabase.co",
    supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InN3Z3J0Ymp4dHdyc3hyZ2ZnaGhhIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjU4MDk2MjksImV4cCI6MjA4MTM4NTYyOX0.d6v6B9WNCX4UxdoVAHG9J9ZDWRljrEjChHgwPuBX2P0"
) {
    httpEngine = CIO.create()
    install(Postgrest)
    install(Realtime)
}