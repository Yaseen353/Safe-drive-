package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// FairGo Official Brand Palette
val FairGoMint = Color(0xFF00D2B4)          // Vibrant Mint Teal — Primary action buttons, pickup pin, verified badges
val FairGoMintDark = Color(0xFF009E8B)      // Pressed / high-contrast teal
val FairGoMintLight = Color(0xFF2DD4BF)     // Dark-mode accent teal
val FairGoMintTint = Color(0xFFF0FDFA)      // Subtle soft teal card tint (active vehicle card, badges)
val FairGoMintContainer = Color(0xFFCCFBF1) // Soft teal pill container
val OnFairGoMintContainer = Color(0xFF115E59)

val FairGoSlate = Color(0xFF1E293B)         // Midnight Slate — Headers, active tabs, destination pin, bottom nav
val FairGoSlateDeep = Color(0xFF0F172A)     // Deep Midnight Slate gradient end
val FairGoSlateLight = Color(0xFF334155)    // Secondary dark surface
val FairGoSlateContainer = Color(0xFFE2E8F0)
val OnFairGoSlateContainer = Color(0xFF0F172A)

val FairGoAmber = Color(0xFFF59E0B)         // Warm Amber — Star ratings & "Best Value" offer tags
val FairGoAmberDark = Color(0xFFB45309)     // Accessible amber text on light surfaces
val FairGoAmberContainer = Color(0xFFFEF3C7)

val FairGoCoralSos = Color(0xFFEF4444)      // Coral Red — Strictly for floating SOS safety button & critical alerts
val FairGoCoralDark = Color(0xFFDC2626)
val FairGoCoralContainer = Color(0xFFFEE2E2)

// Neutrals (Light Mode — Eye-Strain-Free Cool Grey Canvas + Soft Off-White Bento Cards)
val FairGoCanvas = Color(0xFFE6EDF4)        // Comfortable cool-gray backdrop (reduces glare)
val FairGoWhite = Color(0xFFF8FAFC)         // Soft off-white Bento card surface (no harsh pure white)
val FairGoSoftGrey = Color(0xFFF1F5F9)      // Soft cool-gray secondary surface / inputs
val FairGoInk = Color(0xFF0F172A)           // High-contrast Midnight Slate ink
val FairGoInkMuted = Color(0xFF475569)      // Readable muted slate secondary text
val FairGoBorder = Color(0xFFCBD5E1)        // Crisp subtle hairline border

// Semantic Compatibility Tokens (mapped to FairGo palette across all existing screens)
val DeepBlue = FairGoSlate
val DeepBlueDark = FairGoSlateDeep
val DeepBlueLight = FairGoSlateLight
val SkyContainer = FairGoSlateContainer
val OnSkyContainer = OnFairGoSlateContainer

val Emerald = FairGoMint
val EmeraldDark = FairGoMintDark
val EmeraldContainer = FairGoMintContainer
val OnEmeraldContainer = OnFairGoMintContainer

val WhatsAppGreen = Color(0xFF15803D)
val AmberWarning = FairGoAmberDark
val AmberContainer = FairGoAmberContainer
val DangerRed = FairGoCoralSos
val DangerContainer = FairGoCoralContainer

val CanvasLight = FairGoCanvas
val SurfaceWhite = FairGoWhite
val SurfaceSubtle = FairGoSoftGrey
val InkPrimary = FairGoInk
val InkSecondary = FairGoInkMuted
val OutlineHairline = FairGoBorder

// Neutrals (Dark Mode)
val CanvasDark = Color(0xFF0B1120)
val SurfaceDark = Color(0xFF131C2E)
val SurfaceDarkVariant = Color(0xFF1E293B)
val InkLight = Color(0xFFF8FAFC)
val InkLightMuted = Color(0xFF94A3B8)
val OutlineDark = Color(0xFF334155)
val DeepBlueOnDark = FairGoMintLight
val DeepBlueContainerDark = Color(0xFF1E293B)
val EmeraldOnDark = FairGoMintLight
val EmeraldContainerDark = Color(0xFF115E59)
