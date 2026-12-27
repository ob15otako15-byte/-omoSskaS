package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM owned_cards")
    fun observeOwnedCards(): Flow<List<OwnedCardEntity>>

    @Query("SELECT * FROM owned_cards")
    suspend fun getOwnedCardsOnce(): List<OwnedCardEntity>

    @Query("SELECT * FROM owned_cards WHERE cardId = :cardId")
    suspend fun getOwnedCard(cardId: String): OwnedCardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOwnedCard(card: OwnedCardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOwnedCards(cards: List<OwnedCardEntity>)

    @Query("SELECT * FROM decks ORDER BY deckId ASC")
    fun observeDecks(): Flow<List<DeckEntity>>

    @Query("SELECT * FROM decks WHERE deckId = :deckId")
    suspend fun getDeck(deckId: Int): DeckEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDeck(deck: DeckEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDecks(decks: List<DeckEntity>)

    @Query("SELECT * FROM stage_progress")
    fun observeStageProgress(): Flow<List<StageProgressEntity>>

    @Query("SELECT * FROM stage_progress WHERE stageId = :stageId")
    suspend fun getStageProgress(stageId: String): StageProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStageProgress(stage: StageProgressEntity)

    @Query("SELECT * FROM chests ORDER BY earnedTimestamp DESC")
    fun observeChests(): Flow<List<ChestEntity>>

    @Query("SELECT * FROM chests WHERE chestId = :chestId")
    suspend fun getChest(chestId: Long): ChestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChest(chest: ChestEntity): Long

    @Query("DELETE FROM chests WHERE chestId = :chestId")
    suspend fun deleteChest(chestId: Long)

    @Query("SELECT * FROM achievements")
    fun observeAchievements(): Flow<List<AchievementStateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(state: AchievementStateEntity)

    @Query("DELETE FROM player_profile")
    suspend fun clearProfile()

    @Query("DELETE FROM owned_cards")
    suspend fun clearCards()

    @Query("DELETE FROM decks")
    suspend fun clearDecks()

    @Query("DELETE FROM stage_progress")
    suspend fun clearStages()

    @Query("DELETE FROM chests")
    suspend fun clearChests()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()
}
