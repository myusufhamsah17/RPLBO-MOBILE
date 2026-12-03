package id.co.suskacoffee.kopikas.data.remote

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import id.co.suskacoffee.kopikas.data.remote.dto.AuthSessionDto
import id.co.suskacoffee.kopikas.data.remote.dto.PosShiftDto
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore by preferencesDataStore(name = "pos_session")

data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val role: String,
    val loginAtMillis: Long,
    val shiftId: String? = null,
    val shiftType: String? = null,
    val openingCashRupiah: Long? = null
)

@Singleton
class AuthSessionStore @Inject constructor(
    @ApplicationContext context: Context
) {
    private val dataStore = context.sessionDataStore

    @Volatile
    private var tokens: AuthTokens? = null

    private object Keys {
        val accessToken = stringPreferencesKey("access_token")
        val refreshToken = stringPreferencesKey("refresh_token")
        val userId = stringPreferencesKey("user_id")
        val role = stringPreferencesKey("role")
        val loginAtMillis = longPreferencesKey("login_at_millis")
        val shiftId = stringPreferencesKey("shift_id")
        val shiftType = stringPreferencesKey("shift_type")
        val openingCashRupiah = longPreferencesKey("opening_cash_rupiah")
    }

    companion object {
        const val SESSION_DURATION_MILLIS = 12 * 60 * 60 * 1000L
    }

    fun current(): AuthTokens? = tokens

    suspend fun restore(): AuthTokens? {
        val preferences = dataStore.data.first()
        val accessToken = preferences[Keys.accessToken] ?: return null
        val refreshToken = preferences[Keys.refreshToken] ?: return null
        val userId = preferences[Keys.userId] ?: return null
        val loginAtMillis = preferences[Keys.loginAtMillis] ?: return null
        val restored = AuthTokens(
            accessToken = accessToken,
            refreshToken = refreshToken,
            userId = userId,
            role = preferences[Keys.role].orEmpty(),
            loginAtMillis = loginAtMillis,
            shiftId = preferences[Keys.shiftId],
            shiftType = preferences[Keys.shiftType],
            openingCashRupiah = preferences[Keys.openingCashRupiah]
        )
        val sessionAge = System.currentTimeMillis() - restored.loginAtMillis
        if (sessionAge < 0 || sessionAge >= SESSION_DURATION_MILLIS) {
            clear()
            return null
        }
        tokens = restored
        return restored
    }

    suspend fun update(
        session: AuthSessionDto,
        role: String = tokens?.role.orEmpty()
    ) {
        val current = tokens?.takeIf { it.userId == session.user.id }
        save(
            AuthTokens(
                accessToken = session.accessToken,
                refreshToken = session.refreshToken,
                userId = session.user.id,
                role = role,
                loginAtMillis = current?.loginAtMillis ?: System.currentTimeMillis(),
                shiftId = current?.shiftId,
                shiftType = current?.shiftType,
                openingCashRupiah = current?.openingCashRupiah
            )
        )
    }

    suspend fun updateRole(role: String) {
        tokens?.let { save(it.copy(role = role)) }
    }

    suspend fun saveShift(shift: PosShiftDto) {
        tokens?.let {
            save(
                it.copy(
                    shiftId = shift.id,
                    shiftType = shift.shiftType,
                    openingCashRupiah = shift.openingCashRupiah
                )
            )
        }
    }

    private suspend fun save(session: AuthTokens) {
        tokens = session
        dataStore.edit { preferences ->
            preferences[Keys.accessToken] = session.accessToken
            preferences[Keys.refreshToken] = session.refreshToken
            preferences[Keys.userId] = session.userId
            preferences[Keys.role] = session.role
            preferences[Keys.loginAtMillis] = session.loginAtMillis
            if (session.shiftId == null) preferences.remove(Keys.shiftId)
            else preferences[Keys.shiftId] = session.shiftId
            if (session.shiftType == null) preferences.remove(Keys.shiftType)
            else preferences[Keys.shiftType] = session.shiftType
            if (session.openingCashRupiah == null) preferences.remove(Keys.openingCashRupiah)
            else preferences[Keys.openingCashRupiah] = session.openingCashRupiah
        }
    }

    suspend fun clear() {
        tokens = null
        dataStore.edit { it.clear() }
    }
}
