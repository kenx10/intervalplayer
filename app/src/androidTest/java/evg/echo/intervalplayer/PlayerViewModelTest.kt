package evg.echo.intervalplayer

/*

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import evg.echo.intervalplayer.domain.MediaPlayer
import evg.echo.intervalplayer.vm.PlayerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.TestCoroutineDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runBlockingTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlayerViewModelTest {
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = TestCoroutineDispatcher()
    private lateinit var viewModel: PlayerViewModel
    private val mediaPlayer: MediaPlayer = mock()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = PlayerViewModel(mediaPlayer)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        testDispatcher.cleanupTestCoroutines()
    }

    @Test
    fun `play should call mediaPlayer play and update isPlaying`() = runBlockingTest {
        val url = "test_url"
        whenever(mediaPlayer.isPlaying()).thenReturn(true)

        viewModel.play(url)

        verify(mediaPlayer).play(url)
        assertTrue(viewModel.isPlaying.value)
    }

    @Test
    fun `pause should call mediaPlayer pause and update isPlaying`() = runBlockingTest {
        viewModel.pause()

        verify(mediaPlayer).pause()
        assertFalse(viewModel.isPlaying.value)
    }
}

*/
