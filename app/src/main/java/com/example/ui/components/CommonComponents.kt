package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.data.model.ApprovalStatus
import com.example.data.model.ProjectReviewStatus
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajErrorContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import com.example.ui.theme.RawajWarning
import com.example.ui.theme.RawajWarningContainer

@Composable
fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor
            )
        }
    }
}

@Composable
fun ApprovalStatusBadge(status: ApprovalStatus, modifier: Modifier = Modifier) {
    when (status) {
        ApprovalStatus.APPROVED -> StatusBadge(
            text = status.labelAr,
            containerColor = RawajSuccessContainer,
            contentColor = RawajSuccess,
            icon = Icons.Default.CheckCircle,
            modifier = modifier
        )
        ApprovalStatus.PENDING -> StatusBadge(
            text = status.labelAr,
            containerColor = RawajWarningContainer,
            contentColor = RawajWarning,
            icon = Icons.Default.HourglassTop,
            modifier = modifier
        )
        ApprovalStatus.REJECTED -> StatusBadge(
            text = status.labelAr,
            containerColor = RawajErrorContainer,
            contentColor = RawajError,
            icon = Icons.Default.Warning,
            modifier = modifier
        )
        ApprovalStatus.DUPLICATE -> StatusBadge(
            text = status.labelAr,
            containerColor = RawajErrorContainer,
            contentColor = RawajError,
            icon = Icons.Default.Warning,
            modifier = modifier
        )
    }
}

@Composable
fun ProjectReviewBadge(status: ProjectReviewStatus, modifier: Modifier = Modifier) {
    when (status) {
        ProjectReviewStatus.FEATURED -> StatusBadge(
            text = status.labelAr,
            containerColor = RawajGoldContainer,
            contentColor = RawajGold,
            icon = Icons.Default.Star,
            modifier = modifier
        )
        ProjectReviewStatus.SUBMITTED -> StatusBadge(
            text = status.labelAr,
            containerColor = RawajSuccessContainer,
            contentColor = RawajSuccess,
            icon = Icons.Default.CheckCircle,
            modifier = modifier
        )
        ProjectReviewStatus.NEEDS_REVISION -> StatusBadge(
            text = status.labelAr,
            containerColor = RawajWarningContainer,
            contentColor = RawajWarning,
            icon = Icons.Default.Warning,
            modifier = modifier
        )
    }
}

@Composable
fun LockChip(isUnlocked: Boolean, isCompleted: Boolean, modifier: Modifier = Modifier) {
    when {
        isCompleted -> StatusBadge(
            text = "مكتمل",
            containerColor = RawajSuccessContainer,
            contentColor = RawajSuccess,
            icon = Icons.Default.CheckCircle,
            modifier = modifier
        )
        isUnlocked -> StatusBadge(
            text = "متاح الآن",
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = modifier
        )
        else -> StatusBadge(
            text = "مغلق",
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            icon = Icons.Default.Lock,
            modifier = modifier
        )
    }
}
