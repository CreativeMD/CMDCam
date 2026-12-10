package team.creative.cmdcam.common.command.argument;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import team.creative.cmdcam.common.math.interpolation.CamPitchMode;
import team.creative.cmdcam.common.scene.mode.CamMode;

public class CamPitchModeArgument implements SerializableArgument.ContextFree<CamPitchMode> {
    
    public static final CamPitchModeArgument INSTANCE = new CamPitchModeArgument();
    public static final SerializableArgument.Type<CamPitchModeArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    
    public static CamPitchMode getMode(final CommandContext<?> context, final String name) {
        return context.getArgument(name, CamPitchMode.class);
    }
    
    public static ArgumentType<CamPitchMode> argument() {
        return INSTANCE.toBrigadier();
    }
    
    @Override
    public Type<? extends ContextFree<CamPitchMode>> type() {
        return TYPE;
    }
    
    @Override
    public CamPitchMode parse(StringReader reader) throws CommandSyntaxException {
        final int start = reader.getCursor();
        final String result = reader.readString();
        try {
            return CamPitchMode.of(result);
        } catch (IllegalArgumentException e) {
            reader.setCursor(start);
            throw new CommandSyntaxException(new SimpleCommandExceptionType(new LiteralMessage("Invalid mode")), Component.translatable("invalid_mode"));
        }
    }
    
    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        for (String type : CamPitchMode.NAMES)
            builder.suggest(type);
        return builder.buildFuture();
    }
    
    @Override
    public Collection<String> getExamples() {
        return CamMode.REGISTRY.keys();
    }
    
}
