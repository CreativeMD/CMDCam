package team.creative.cmdcam.common.command.argument;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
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
import team.creative.cmdcam.common.math.interpolation.CamInterpolation;

public class InterpolationArgument implements SerializableArgument.ContextFree<String> {
    
    public static final InterpolationArgument INSTANCE = new InterpolationArgument();
    public static final SerializableArgument.Type<InterpolationArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    
    public static ArgumentType<String> argument() {
        return INSTANCE.toBrigadier();
    }
    
    public static ArgumentType<String> interpolation() {
        return INSTANCE.toBrigadier();
    }
    
    public static ArgumentType<String> interpolationAll() {
        return AllInterpolationArgument.INSTANCE.toBrigadier();
    }
    
    @Override
    public Type<? extends ContextFree<String>> type() {
        return TYPE;
    }
    
    @Override
    public String parse(StringReader reader) throws CommandSyntaxException {
        final int start = reader.getCursor();
        final String result = reader.readString();
        if (!isAllowed(result)) {
            reader.setCursor(start);
            throw new CommandSyntaxException(new SimpleCommandExceptionType(new LiteralMessage("Invalid interpolation")), Component.translatable("invalid_mode"));
        }
        
        return result;
    }
    
    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        for (String type : getAll())
            builder.suggest(type);
        return builder.buildFuture();
    }
    
    @Override
    public Collection<String> getExamples() {
        return getAll();
    }
    
    public Collection<String> getAll() {
        return CamInterpolation.REGISTRY.keys();
    }
    
    public boolean isAllowed(String result) {
        return CamInterpolation.REGISTRY.contains(result);
    }
    
    public static class AllInterpolationArgument extends InterpolationArgument {
        
        public static final AllInterpolationArgument INSTANCE = new AllInterpolationArgument();
        public static final SerializableArgument.Type<AllInterpolationArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
        
        public static final List<String> EXAMPLES;
        
        @Override
        public Type<? extends ContextFree<String>> type() {
            return TYPE;
        }
        
        @Override
        public boolean isAllowed(String result) {
            return result.equalsIgnoreCase("all") || super.isAllowed(result);
        }
        
        @Override
        public Collection<String> getAll() {
            return EXAMPLES;
        }
        
        static {
            EXAMPLES = new ArrayList<>();
            EXAMPLES.add("all");
            EXAMPLES.addAll(CamInterpolation.REGISTRY.keys());
        }
        
    }
    
}
