package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajPlum

/**
 * بيانات التواصل الرسمية لمنصة رواج كود.
 */
object RawajContactInfo {
    const val EMAIL_ADDRESS = "saad@rawajye.com"
    const val ADMIN_WHATSAPP_DISPLAY = "770600046"
    const val ADMIN_WHATSAPP_INTL = "967770600046"
    const val CUSTOMER_SERVICE_WHATSAPP_DISPLAY = "730005955"
    const val CUSTOMER_SERVICE_WHATSAPP_INTL = "967730005955"

    fun openEmail(context: Context) {
        val mailUri = Uri.parse(
            "mailto:${Uri.encode(EMAIL_ADDRESS)}?subject=${Uri.encode("استفسار من تطبيق رواج كود")}"
        )
        val intent = Intent(Intent.ACTION_SENDTO, mailUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            copyContactToClipboard(context, "البريد الإلكتروني", EMAIL_ADDRESS)
        }
    }

    fun openWhatsApp(context: Context, intlDigits: String, displayNumber: String, labelAr: String) {
        val waUri = Uri.parse("https://wa.me/$intlDigits")
        val intent = Intent(Intent.ACTION_VIEW, waUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            copyContactToClipboard(context, labelAr, displayNumber)
        }
    }

    fun copyContactToClipboard(context: Context, labelAr: String, value: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(labelAr, value))
        Toast.makeText(context, "تم نسخ $labelAr: $value", Toast.LENGTH_SHORT).show()
    }
}

private val WhatsAppBrandGreen = Color(0xFF25D366)
private val WhatsAppBrandDeep = Color(0xFF128C7E)
private val WhatsAppSoftBg = Color(0xFFE7F9EE)

/**
 * بطاقة أيقونات معلومات التواصل المباشر لمنصة رواج كود (البريد الإلكتروني، واتساب الإدارة، واتساب خدمة العملاء).
 * متجاوبة تلقائياً: صفان متناسقان على الهواتف وصف ثلاثي على الأجهزة اللوحية.
 */
@Composable
fun RawajContactChannelsCard(
    modifier: Modifier = Modifier,
    title: String = "تواصل معنا مباشرة",
    subtitle: String = "فريق إدارة وخدمة عملاء رواج كود جاهز لمساعدتك",
    testTagPrefix: String = "contact"
) {
    val context = LocalContext.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_channels_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.SupportAgent,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 540.dp
                if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WhatsAppContactTile(
                            labelAr = "واتساب الإدارة",
                            numberDisplay = RawajContactInfo.ADMIN_WHATSAPP_DISPLAY,
                            accentColor = WhatsAppBrandDeep,
                            onOpen = {
                                RawajContactInfo.openWhatsApp(
                                    context,
                                    RawajContactInfo.ADMIN_WHATSAPP_INTL,
                                    RawajContactInfo.ADMIN_WHATSAPP_DISPLAY,
                                    "واتساب الإدارة"
                                )
                            },
                            onCopy = {
                                RawajContactInfo.copyContactToClipboard(
                                    context,
                                    "واتساب الإدارة",
                                    RawajContactInfo.ADMIN_WHATSAPP_DISPLAY
                                )
                            },
                            testTag = "${testTagPrefix}_whatsapp_admin_button",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        WhatsAppContactTile(
                            labelAr = "واتساب خدمة العملاء",
                            numberDisplay = RawajContactInfo.CUSTOMER_SERVICE_WHATSAPP_DISPLAY,
                            accentColor = WhatsAppBrandGreen,
                            onOpen = {
                                RawajContactInfo.openWhatsApp(
                                    context,
                                    RawajContactInfo.CUSTOMER_SERVICE_WHATSAPP_INTL,
                                    RawajContactInfo.CUSTOMER_SERVICE_WHATSAPP_DISPLAY,
                                    "واتساب خدمة العملاء"
                                )
                            },
                            onCopy = {
                                RawajContactInfo.copyContactToClipboard(
                                    context,
                                    "واتساب خدمة العملاء",
                                    RawajContactInfo.CUSTOMER_SERVICE_WHATSAPP_DISPLAY
                                )
                            },
                            testTag = "${testTagPrefix}_whatsapp_support_button",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        EmailContactTile(
                            emailAddress = RawajContactInfo.EMAIL_ADDRESS,
                            onOpen = { RawajContactInfo.openEmail(context) },
                            onCopy = {
                                RawajContactInfo.copyContactToClipboard(
                                    context,
                                    "البريد الإلكتروني",
                                    RawajContactInfo.EMAIL_ADDRESS
                                )
                            },
                            testTag = "${testTagPrefix}_email_button",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            WhatsAppContactTile(
                                labelAr = "واتساب الإدارة",
                                numberDisplay = RawajContactInfo.ADMIN_WHATSAPP_DISPLAY,
                                accentColor = WhatsAppBrandDeep,
                                onOpen = {
                                    RawajContactInfo.openWhatsApp(
                                        context,
                                        RawajContactInfo.ADMIN_WHATSAPP_INTL,
                                        RawajContactInfo.ADMIN_WHATSAPP_DISPLAY,
                                        "واتساب الإدارة"
                                    )
                                },
                                onCopy = {
                                    RawajContactInfo.copyContactToClipboard(
                                        context,
                                        "واتساب الإدارة",
                                        RawajContactInfo.ADMIN_WHATSAPP_DISPLAY
                                    )
                                },
                                testTag = "${testTagPrefix}_whatsapp_admin_button",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            WhatsAppContactTile(
                                labelAr = "واتساب خدمة العملاء",
                                numberDisplay = RawajContactInfo.CUSTOMER_SERVICE_WHATSAPP_DISPLAY,
                                accentColor = WhatsAppBrandGreen,
                                onOpen = {
                                    RawajContactInfo.openWhatsApp(
                                        context,
                                        RawajContactInfo.CUSTOMER_SERVICE_WHATSAPP_INTL,
                                        RawajContactInfo.CUSTOMER_SERVICE_WHATSAPP_DISPLAY,
                                        "واتساب خدمة العملاء"
                                    )
                                },
                                onCopy = {
                                    RawajContactInfo.copyContactToClipboard(
                                        context,
                                        "واتساب خدمة العملاء",
                                        RawajContactInfo.CUSTOMER_SERVICE_WHATSAPP_DISPLAY
                                    )
                                },
                                testTag = "${testTagPrefix}_whatsapp_support_button",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }

                        EmailContactRow(
                            emailAddress = RawajContactInfo.EMAIL_ADDRESS,
                            onOpen = { RawajContactInfo.openEmail(context) },
                            onCopy = {
                                RawajContactInfo.copyContactToClipboard(
                                    context,
                                    "البريد الإلكتروني",
                                    RawajContactInfo.EMAIL_ADDRESS
                                )
                            },
                            testTag = "${testTagPrefix}_email_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WhatsAppContactTile(
    labelAr: String,
    numberDisplay: String,
    accentColor: Color,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = WhatsAppSoftBg.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
        modifier = modifier
            .heightIn(min = 96.dp)
            .semantics { contentDescription = "$labelAr $numberDisplay" }
            .clickable(role = Role.Button, onClick = onOpen)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WhatsAppEmblemBadge(
                    badgeColor = accentColor,
                    size = 36.dp
                )
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("${testTag}_copy")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "نسخ $labelAr",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = labelAr,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = WhatsAppBrandDeep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = numberDisplay,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun EmailContactTile(
    emailAddress: String,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = RawajCyanContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, RawajCyan.copy(alpha = 0.28f)),
        modifier = modifier
            .heightIn(min = 96.dp)
            .semantics { contentDescription = "البريد الإلكتروني $emailAddress" }
            .clickable(role = Role.Button, onClick = onOpen)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = RawajPlum,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("${testTag}_copy")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "نسخ البريد الإلكتروني",
                        tint = RawajPlum,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = "البريد الإلكتروني",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = RawajPlum,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = emailAddress,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EmailContactRow(
    emailAddress: String,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = RawajCyanContainer.copy(alpha = 0.50f),
        border = BorderStroke(1.dp, RawajCyan.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .semantics { contentDescription = "البريد الإلكتروني $emailAddress" }
            .clickable(role = Role.Button, onClick = onOpen)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = RawajPlum,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "البريد الإلكتروني الرسمي",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = RawajPlum
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = emailAddress,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onCopy,
                modifier = Modifier.testTag("${testTag}_copy")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "نسخ البريد الإلكتروني",
                    tint = RawajPlum,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * أيقونة واتساب مميزة (فقاعة محادثة خضراء مع رمز الهاتف) مصممة بالرسم المتجهي لضمان وضوح عالٍ في جميع الأحجام.
 */
@Composable
private fun WhatsAppEmblemBadge(
    badgeColor: Color,
    size: Dp
) {
    Surface(
        shape = CircleShape,
        color = badgeColor,
        modifier = Modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(size * 0.68f)) {
                val r = this.size.minDimension * 0.42f
                val cx = this.size.width * 0.52f
                val cy = this.size.height * 0.46f
                drawCircle(
                    color = Color.White,
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = this.size.minDimension * 0.11f)
                )
                val tailPath = Path().apply {
                    moveTo(cx - r * 0.72f, cy + r * 0.56f)
                    lineTo(this@Canvas.size.width * 0.10f, this@Canvas.size.height * 0.92f)
                    lineTo(cx - r * 0.18f, cy + r * 0.88f)
                }
                drawPath(
                    path = tailPath,
                    color = Color.White,
                    style = Stroke(
                        width = this.size.minDimension * 0.10f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.34f)
            )
        }
    }
}
