package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ApiUsageLogEntity
import com.example.data.local.GenerationEntity
import com.example.data.local.UserEntity
import com.example.model.SubscriptionPlan
import com.example.model.UserRole
import com.example.ui.components.formatCompactNumber
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.VioletGlow
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.WhitePure

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminScreen(
  currentAdmin: UserEntity,
  users: List<UserEntity>,
  allGenerations: List<GenerationEntity>,
  recentLogs: List<ApiUsageLogEntity>,
  onUpdateUserPlan: (UserEntity, SubscriptionPlan) -> Unit,
  onAddCredits: (UserEntity, Int) -> Unit,
  onResetUsage: (UserEntity) -> Unit,
  onToggleActive: (UserEntity) -> Unit,
  onToggleRole: (UserEntity) -> Unit,
) {
  if (currentAdmin.role != UserRole.ADMIN.name) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(24.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = Icons.Rounded.AdminPanelSettings,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(48.dp),
      )
      Spacer(modifier = Modifier.height(12.dp))
      Text("Admin Access Required", style = MaterialTheme.typography.titleLarge)
      Text(
        text = "Only Workspace Admin accounts can manage users, plans, and API usage logs.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    return
  }

  var selectedSection by remember { mutableIntStateOf(0) } // 0 = Overview & Users, 1 = API Usage Logs
  val totalChars = allGenerations.sumOf { it.characterCount }
  val paidUsers = users.count { it.planId != SubscriptionPlan.FREE.id }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = NavyDeep),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AdminPanelSettings,
            contentDescription = null,
            tint = VioletGlow,
          )
          Text(
            text = "Admin Console",
            style = MaterialTheme.typography.titleLarge,
            color = WhitePure,
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AdminKpiTile("Users", users.size.toString(), Modifier.weight(1f))
          AdminKpiTile("Paid Plans", paidUsers.toString(), Modifier.weight(1f))
          AdminKpiTile("Generations", allGenerations.size.toString(), Modifier.weight(1f))
          AdminKpiTile("Chars", formatCompactNumber(totalChars), Modifier.weight(1f))
        }
      }
    }

    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      SegmentedButton(
        selected = selectedSection == 0,
        onClick = { selectedSection = 0 },
        shape = SegmentedButtonDefaults.itemShape(0, 2),
        icon = { Icon(Icons.Rounded.Group, contentDescription = null, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.testTag("admin_tab_users"),
      ) {
        Text("Users & Credits (${users.size})")
      }
      SegmentedButton(
        selected = selectedSection == 1,
        onClick = { selectedSection = 1 },
        shape = SegmentedButtonDefaults.itemShape(1, 2),
        icon = { Icon(Icons.Rounded.Api, contentDescription = null, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.testTag("admin_tab_api_logs"),
      ) {
        Text("API Monitor (${recentLogs.size})")
      }
    }

    if (selectedSection == 0) {
      LazyColumn(
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(users, key = { it.id }) { target ->
          val plan = SubscriptionPlan.fromId(target.planId)
          val remaining = (target.monthlyCreditsLimit - target.creditsUsed).coerceAtLeast(0)
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("admin_user_card_${target.id}"),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(target.fullName, style = MaterialTheme.typography.titleMedium)
                  Text(
                    text = target.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = if (target.isActive) "Active" else "Suspended",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (target.isActive) EmeraldSuccess else MaterialTheme.colorScheme.error,
                  )
                  Switch(
                    checked = target.isActive,
                    onCheckedChange = { onToggleActive(target) },
                    modifier = Modifier.testTag("admin_toggle_active_${target.id}"),
                  )
                }
              }

              Text(
                text = "Credits: ${formatCompactNumber(remaining)} remaining (${formatCompactNumber(target.creditsUsed)} / ${formatCompactNumber(target.monthlyCreditsLimit)})",
                style = MaterialTheme.typography.bodySmall,
                color = VioletPrimary,
              )

              Text(
                text = "Subscription Plan",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SubscriptionPlan.entries.forEach { p ->
                  FilterChip(
                    selected = plan == p,
                    onClick = { onUpdateUserPlan(target, p) },
                    label = { Text(p.id) },
                    modifier = Modifier.testTag("admin_plan_${target.id}_${p.id.lowercase()}"),
                  )
                }
              }

              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                AssistChip(
                  onClick = { onAddCredits(target, 5_000) },
                  label = { Text("+5K Credits") },
                  leadingIcon = { Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp)) },
                  modifier = Modifier.testTag("admin_add_5k_${target.id}"),
                )
                AssistChip(
                  onClick = { onAddCredits(target, 25_000) },
                  label = { Text("+25K Credits") },
                  leadingIcon = { Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
                AssistChip(
                  onClick = { onResetUsage(target) },
                  label = { Text("Reset Usage") },
                  leadingIcon = { Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
                OutlinedButton(
                  onClick = { onToggleRole(target) },
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.height(36.dp),
                ) {
                  Text(
                    text = if (target.role == UserRole.ADMIN.name) "Role: Admin" else "Role: Creator",
                    style = MaterialTheme.typography.labelSmall,
                  )
                }
              }
            }
          }
        }
      }
    } else {
      if (recentLogs.isEmpty()) {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.BarChart,
              contentDescription = null,
              tint = VioletPrimary,
              modifier = Modifier.size(40.dp),
            )
            Text("No Engine Calls Logged Yet", style = MaterialTheme.typography.titleMedium)
            Text(
              text = "TTS synthesis requests, character counts, and configuration errors appear here in real time.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(bottom = 16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(recentLogs, key = { it.id }) { log ->
            val (bg, fg) = when (log.status) {
              "SUCCESS" -> EmeraldSoft to EmeraldSuccess
              "UNCONFIGURED_CLOUD" -> AmberSoft to AmberWarning
              else -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
            }
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
                    Text(
                      text = log.status,
                      style = MaterialTheme.typography.labelSmall,
                      color = fg,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                  Text(
                    text = formatTimestamp(log.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Text(
                  text = "${log.userEmail} • ${log.engineType} • ${log.languageCode.uppercase()} (${log.charactersProcessed} chars)",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = log.detailMessage,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AdminKpiTile(label: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    color = WhitePure.copy(alpha = 0.08f),
    shape = RoundedCornerShape(12.dp),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = WhitePure,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = VioletGlow,
      )
    }
  }
}
