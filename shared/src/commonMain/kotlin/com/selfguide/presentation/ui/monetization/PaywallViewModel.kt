package com.selfguide.presentation.ui.monetization

import com.selfguide.presentation.mvi.MviViewModel

class PaywallViewModel :
    MviViewModel<PaywallUiState, PaywallIntent, PaywallEffect>(PaywallUiState) {

    override fun onIntent(intent: PaywallIntent) {
        when (intent) {
            is PaywallIntent.UnlockCity -> emitEffect(PaywallEffect.UnlockCity(intent.cityId))
            PaywallIntent.UnlockLifetime -> emitEffect(PaywallEffect.UnlockLifetime)
            PaywallIntent.ManageSubscription -> emitEffect(PaywallEffect.ManageSubscription)
        }
    }
}
