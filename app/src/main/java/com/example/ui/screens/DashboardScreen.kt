package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GenerationEntity
import com.example.data.local.UserEntity
import com.example.model.BillingCycle
import com.example.model.SubscriptionPlan
import com.example.model.UserRole
import com.example.ui.components.GradientActionButton
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.VioletGlow
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.WhitePure

@Composable
fun DashboardScreen(
  user: UserEntity,
  generations: List<GenerationEntity>,
  isDarkTheme: Boolean,
  onToggleDarkMode: (Boolean) -> Unit,
  onUpdatePlan: (SubscriptionPlan, BillingCycle) -> Unit,
  onSignOut: () -> Unit,
) {
  val activePlan = SubscriptionPlan.fromId(user.planId)
  val initialCycle = runCatching { BillingCycle.valueOf(user.billingCycle) }
    .getOrDefault(BillingCycle.MONTHLY)
  var selectedCycle by remember(user.billingCycle) { mutableStateOf(initialCycle) }

  val remainingCredits = (user.monthlyCreditsLimit - user.creditsUsed).coerceAtLeast(0)
  val usageRatio = if (user.monthlyCreditsLimit > 0) {
    (user.creditsUsed.toFloat() / user.monthlyCreditsLimit.toFloat()).coerceIn(0f, 1f)
  } else {
    1f
  }
  val animatedUsage by animateFloatAsState(
    targetValue = usageRatio,
    animationSpec = spring(),
    label = "credit_usage",
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Profile Card
    Card(
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = NavyDeep),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_ayan_emblem),
            contentDescription = "User avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(56.dp)
              .clip(CircleShape),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = user.fullName,
              style = MaterialTheme.typography.titleLarge,
              color = WhitePure,
            )
            Text(
              text = user.email,
              style = MaterialTheme.typography.bodySmall,
              color = WhitePure.copy(alpha = 0.78f),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              RolePill(if (user.role == UserRole.ADMIN.name) "Workspace Admin" else "Creator")
              RolePill(activePlan.displayName)
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = if (isDarkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
              contentDescription = null,
              tint = VioletGlow,
            )
            Text(
              text = "Dark Navy Theme",
              style = MaterialTheme.typography.bodyMedium,
              color = WhitePure,
            )
          }
          Switch(
            checked = isDarkTheme,
            onCheckedChange = onToggleDarkMode,
            modifier = Modifier.testTag("theme_toggle_switch"),
          )
        }

        OutlinedButton(
          onClick = onSignOut,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, WhitePure.copy(alpha = 0.35f)),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("sign_out_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Logout,
            contentDescription = null,
            tint = WhitePure,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Sign Out", color = WhitePure)
        }
      }
    }

    // Monthly Credits & Activity Summary
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Monthly Credit Allowance", style = MaterialTheme.typography.titleMedium)
          Text(
            text = "${formatCompactNumber(remainingCredits)} remaining",
            style = MaterialTheme.typography.labelLarge,
            color = VioletPrimary,
            modifier = Modifier.testTag("remaining_credits_label"),
          )
        }

        LinearProgressIndicator(
          progress = { animatedUsage },
          modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(5.dp)),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          StatBlock("Used", formatCompactNumber(user.creditsUsed))
          StatBlock("Limit", formatCompactNumber(user.monthlyCreditsLimit))
          StatBlock("Tracks", generations.size.toString())
          StatBlock("Saved", generations.count { it.isSaved }.toString())
        }
      }
    }

    // Subscriptions Section
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = VioletPrimary)
      Text("Subscription Plans", style = MaterialTheme.typography.headlineMedium)
    }

    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      BillingCycle.entries.forEachIndexed { index, cycle ->
        SegmentedButton(
          selected = selectedCycle == cycle,
          onClick = { selectedCycle = cycle },
          shape = SegmentedButtonDefaults.itemShape(index, BillingCycle.entries.size),
          modifier = Modifier.testTag("billing_cycle_${cycle.name.lowercase()}"),
        ) {
          val suffix = cycle.discountLabel?.let { " ($it)" } ?: ""
          Text("${cycle.label}$suffix")
        }
      }
    }

    SubscriptionPlan.entries.forEach { plan ->
      val isCurrent = activePlan == plan && initialCycle == selectedCycle
      val price = plan.effectiveMonthlyPrice(selectedCycle)

      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
          width = if (isCurrent) 2.dp else 1.dp,
          color = if (isCurrent) VioletPrimary else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("plan_card_${plan.id.lowercase()}"),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(plan.displayName, style = MaterialTheme.typography.titleLarge)
              Text(
                text = plan.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "$$price",
                style = MaterialTheme.typography.headlineLarge,
                color = VioletPrimary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = if (price == 0) "forever" else "/mo (${selectedCycle.label.lowercase()})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          plan.features.forEach { feat ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = EmeraldSuccess,
                modifier = Modifier.size(16.dp),
              )
              Text(feat, style = MaterialTheme.typography.bodyMedium)
            }
          }

          Spacer(modifier = Modifier.height(2.dp))

          if (isCurrent) {
            Button(
              onClick = {},
              enabled = false,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            ) {
              Text("Current Active Plan")
            }
          } else {
            GradientActionButton(
              text = "Select ${plan.displayName}",
              onClick = { onUpdatePlan(plan, selectedCycle) },
              testTag = "select_plan_${plan.id.lowercase()}",
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
  }
}

@Composable
private fun RolePill(label: String) {
  Surface(
    color = VioletPrimary.copy(alpha = 0.25f),
    shape = RoundedCornerShape(50.dp),
    border = BorderStroke(1.dp, VioletGlow.copy(alpha = 0.5f)),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = WhitePure,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun StatBlock(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
