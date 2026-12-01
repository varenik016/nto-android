package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.format.DateTimeFormatter

private val DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private val TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm")
private val DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    val validPeriodText = if (pass.validFrom.toLocalDate() == pass.validTo.toLocalDate()) {
        stringResource(
            R.string.pass_valid_same_day,
            pass.validFrom.format(DATE_FORMATTER),
            pass.validFrom.format(TIME_FORMATTER),
            pass.validTo.format(TIME_FORMATTER),
        )
    } else {
        stringResource(
            R.string.pass_valid_range,
            pass.validFrom.format(DATE_TIME_FORMATTER),
            pass.validTo.format(DATE_TIME_FORMATTER),
        )
    }

    val entriesLimitText = when {
        pass.maxEntries == 1 -> stringResource(R.string.pass_single_entry)
        else -> {
            val n = pass.maxEntries
            val mod100 = n % 100
            val mod10 = n % 10
            val resId = when {
                mod10 == 1 && mod100 != 11 -> R.string.pass_entries_limit_one
                mod10 in 2..4 && mod100 !in 12..14 -> R.string.pass_entries_limit_few
                else -> R.string.pass_entries_limit_many
            }
            stringResource(resId, n)
        }
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = pass.visitor.fullName,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.testTag(TestIds.PASS_HOLDER),
            )
            val org = pass.visitor.organization
            if (!org.isNullOrBlank()) {
                Text(
                    text = org,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.testTag(TestIds.PASS_ORGANIZATION),
                )
            }
            Text(
                text = validPeriodText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag(TestIds.PASS_VALID_PERIOD),
            )
            Text(
                text = entriesLimitText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag(TestIds.PASS_ENTRIES_LIMIT),
            )
        }
    }
}
