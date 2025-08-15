package nz.ac.canterbury.seng302.homehelper.unit.validation;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

import java.util.Optional;

import static org.mockito.Mockito.when;

class ChatChannelValidationTests {

    @ParameterizedTest
    @MethodSource("nz.ac.canterbury.seng302.homehelper.data.ChatChannelTestData#validChannelNames")
    void validateChannelName_givenValidChannelName_returnEmptyString(String channelName) {
        Assertions.assertEquals("", ChatChannelValidation.validateChannelName(channelName));
    }

    @ParameterizedTest
    @MethodSource("nz.ac.canterbury.seng302.homehelper.data.ChatChannelTestData#invalidChannelNames")
    void validateChannelName_givenInvalidChannelName_returnErrorMessage(String channelName) {
        Assertions.assertEquals(ChatChannelValidation.CHANNEL_NAME_INVALID, ChatChannelValidation.validateChannelName(channelName));
    }

    @ParameterizedTest
    @MethodSource("nz.ac.canterbury.seng302.homehelper.data.ChatChannelTestData#emptyChannelNames")
    void validateChannelName_givenInvalidChannelName_returnErrorMessage(String channelName) {
        Assertions.assertEquals(ChatChannelValidation.CHANNEL_NAME_EMPTY, ChatChannelValidation.validateChannelName(channelName));
    }

    @ParameterizedTest
    @MethodSource("nz.ac.canterbury.seng302.homehelper.data.ChatChannelTestData#tooLongChannelNames")
    void validateChannelName_givenInvalidChannelName_returnErrorMessage(String channelName) {
        Assertions.assertEquals(ChatChannelValidation.CHANNEL_NAME_TOO_LONG, ChatChannelValidation.validateChannelName(channelName));
    }

    @Test
    void validateChannelName_nameAlreadyInUse_returnErrorMessage() {
        ChatChannelRepository chatChannelRepository = Mockito.mock(ChatChannelRepository.class);
        when(chatChannelRepository.findByName(Mockito.anyString()))
                .thenReturn(Optional.of(new ChatChannel("renovation")));
        Assertions.assertEquals(ChatChannelValidation.NAME_IN_USE,
                ChatChannelValidation.validateChannelName(chatChannelRepository, "renovation"));
    }

}
