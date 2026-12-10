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
import team.creative.cmdcam.common.scene.mode.CamMode;

public class CamModeArgument implements SerializableArgument.ContextFree<String> {
    
    public static final CamModeArgument INSTANCE = new CamModeArgument();
    public static final SerializableArgument.Type<CamModeArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    
    public static ArgumentType<String> argument() {
        return INSTANCE.toBrigadier();
    }
    
    @Override
    public Type<? extends ContextFree<String>> type() {
        return TYPE;
    }
    
    @Override
    public String parse(StringReader reader) throws CommandSyntaxException {
        final int start = reader.getCursor();
        final String result = reader.readString();
        if (CamMode.REGISTRY.get(result) == null) {
            reader.setCursor(start);
            throw new CommandSyntaxException(new SimpleCommandExceptionType(new LiteralMessage("Invalid mode")), Component.translatable("invalid_mode"));
        }
        
        return result;
    }
    
    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        for (String type : CamMode.REGISTRY.keys())
            builder.suggest(type);
        return builder.buildFuture();
    }
    
    @Override
    public Collection<String> getExamples() {
        return CamMode.REGISTRY.keys();
    }
    
}
