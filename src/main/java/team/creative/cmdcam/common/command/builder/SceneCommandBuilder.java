package team.creative.cmdcam.common.command.builder;

import com.mojang.brigadier.builder.ArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import team.creative.cmdcam.common.command.CamCommandProcessor;
import team.creative.cmdcam.common.command.argument.CamModeArgument;
import team.creative.cmdcam.common.command.argument.CamPitchModeArgument;
import team.creative.cmdcam.common.command.argument.DurationArgument;
import team.creative.cmdcam.common.command.argument.InterpolationArgument;
import team.creative.cmdcam.common.math.interpolation.CamInterpolation;
import team.creative.cmdcam.common.math.interpolation.CamPitchMode;
import team.creative.cmdcam.common.scene.CamScene;
import team.creative.cmdcam.common.scene.attribute.CamAttribute;

public class SceneCommandBuilder {
    
    public static void scene(ArgumentBuilder<CommandSourceStack, ?> origin, CamCommandProcessor processor) {
        ArgumentBuilder<CommandSourceStack, ?> original = origin;
        
        if (processor.requiresSceneName())
            origin = Commands.argument("name", StringArgument.string());
        
        origin.then(Commands.literal("clear").executes((x) -> {
            processor.getScene(x).points.clear();
            processor.markDirty(x);
            x.getSource().sendSuccess(() -> Component.translatable("scene.clear"), false);
            return 0;
        }));
        
        origin.then(new PointArgumentBuilder("add", (x, point) -> {
            processor.getScene(x).points.add(point);
            processor.markDirty(x);
            x.getSource().sendSuccess(() -> Component.translatable("scene.add", processor.getScene(x).points.size()), false);
        }, processor));
        
        origin.then(new PointArgumentBuilder("insert", (x, point, index) -> {
            processor.getScene(x).points.add(index, point);
            processor.markDirty(x);
            x.getSource().sendSuccess(() -> Component.translatable("scene.insert", index + 1), false);
        }, processor));
        
        origin.then(new PointArgumentBuilder("set", (x, point, index) -> {
            processor.getScene(x).points.set(index, point);
            processor.markDirty(x);
            x.getSource().sendSuccess(() -> Component.translatable("scene.set", index + 1), false);
        }, processor));
        
        origin.then(Commands.literal("remove").then(Commands.argument("index", IntegerArgument.integer()).executes((x) -> {
            int index = IntegerArgument.getInteger(x, "index") - 1;
            CamScene scene = processor.getScene(x);
            if (index >= 0 && index < scene.points.size())
                scene.points.remove(index);
            else
                x.getSource().sendFailure(Component.translatable("scene.index", index + 1));
            processor.markDirty(x);
            return 0;
        })));
        
        origin.then(Commands.literal("duration").executes(x -> {
            x.getSource().sendSuccess(() -> Component.translatable("scene.output.duration", DurationArgument.printDuration(processor.getScene(x).duration)), false);
            return 0;
        }).then(Commands.argument("duration", DurationArgument.argument()).executes(x -> {
            long duration = DurationArgument.getDuration(x, "duration");
            if (duration > 0)
                processor.getScene(x).duration = duration;
            processor.markDirty(x);
            x.getSource().sendSuccess(() -> Component.translatable("scene.duration", DurationArgument.printDuration(duration)), false);
            return 0;
        })));
        
        origin.then(Commands.literal("loops").executes(x -> {
            int loop = processor.getScene(x).loop;
            if (loop == 0)
                x.getSource().sendSuccess(() -> Component.translatable("scene.output.no_loop"), false);
            else if (loop < 0)
                x.getSource().sendSuccess(() -> Component.translatable("scene.output.endless"), false);
            else
                x.getSource().sendSuccess(() -> Component.translatable("scene.output.loops", loop), false);
            return 0;
        }).then(Commands.argument("loop", IntegerArgument.integer(-1)).executes(x -> {
            int loop = IntegerArgument.getInteger(x, "loop");
            processor.getScene(x).loop = loop;
            processor.markDirty(x);
            if (loop == 0)
                x.getSource().sendSuccess(() -> Component.translatable("scene.loop", processor.getScene(x).points.size()), false);
            else if (loop < 0)
                x.getSource().sendSuccess(() -> Component.translatable("scene.loops.endless"), false);
            else
                x.getSource().sendSuccess(() -> Component.translatable("scene.loops", loop), false);
            return 0;
        })));
        
        ArgumentBuilder<CommandSourceStack, ?> tpO = Commands.literal("goto");
        ArgumentBuilder<CommandSourceStack, ?> tp = tpO;
        if (processor.requiresPlayer())
            tp = Commands.argument("players", EntityArgument.players());
        
        tp.then(Commands.argument("index", IntegerArgument.integer(0)).executes(x -> {
            int index = IntegerArgument.getInteger(x, "index") - 1;
            CamScene scene = processor.getScene(x);
            if (index >= 0 && index < scene.points.size())
                processor.teleport(x, index);
            else
                x.getSource().sendFailure(Component.translatable("scene.index", index + 1));
            return 0;
        }));
        if (processor.requiresPlayer())
            origin.then(tpO.then(tp));
        else
            origin.then(tpO);
        
        origin.then(Commands.literal("mode").executes(x -> {
            x.getSource().sendSuccess(() -> Component.translatable("scene.output.mode", processor.getScene(x).mode.title()), false);
            return 0;
        }).then(Commands.argument("mode", CamModeArgument.argument()).executes(x -> {
            processor.getScene(x).setMode(StringArgument.getString(x, "mode"));
            x.getSource().sendSuccess(() -> Component.translatable("scene.mode", processor.getScene(x).mode.title()), false);
            return 0;
        })));
        
        origin.then(new TargetArgumentBuilder("target", true, processor));
        origin.then(new TargetArgumentBuilder("follow", false, processor));
        
        origin.then(new FollowArgumentBuilder(CamAttribute.PITCH, processor)).then(new FollowArgumentBuilder(CamAttribute.YAW, processor)).then(
            new FollowArgumentBuilder(CamAttribute.POSITION, processor));
        
        origin.then(Commands.literal("interpolation").executes((x) -> {
            x.getSource().sendSuccess(() -> Component.translatable("scene.output.interpolation", processor.getScene(x).interpolation.title()), false);
            return 0;
        }).then(Commands.argument("interpolation", InterpolationArgument.interpolation()).executes((x) -> {
            String interpolation = StringArgument.getString(x, "interpolation");
            processor.getScene(x).interpolation = CamInterpolation.REGISTRY.get(interpolation);
            processor.markDirty(x);
            x.getSource().sendSuccess(() -> Component.translatable("scene.interpolation", processor.getScene(x).interpolation.title()), false);
            return 0;
        })));
        
        origin.then(Commands.literal("smooth_start").executes((x) -> {
            x.getSource().sendSuccess(() -> Component.translatable("scene.output.smooth_beginning", processor.getScene(x).smoothBeginning ? Component.translatable(
                "cam.enabled") : Component.translatable("cam.disabled")), false);
            return 0;
        }).then(Commands.argument("value", BooleanArgument.bool()).executes((x) -> {
            boolean value = BooleanArgument.getBool(x, "value");
            processor.getScene(x).smoothBeginning = value;
            processor.markDirty(x);
            x.getSource().sendSuccess(() -> Component.translatable("scene.smooth_beginning", value), false);
            return 0;
        })));
        
        origin.then(Commands.literal("spinning_fix").executes((x) -> {
            x.getSource().sendSuccess(() -> Component.translatable("scene.output.pitch_mode", processor.getScene(x).pitchMode.title()), false);
            return 0;
        }).then(Commands.argument("mode", CamPitchModeArgument.argument()).executes((x) -> {
            CamPitchMode mode = CamPitchModeArgument.getMode(x, "mode");
            processor.getScene(x).pitchMode = mode;
            processor.markDirty(x);
            x.getSource().sendSuccess(() -> Component.translatable("scene.pitch_mode", mode), false);
            return 0;
        })));
        
        origin.then(Commands.literal("distance_timing").executes((x) -> {
            x.getSource().sendSuccess(() -> Component.translatable("scene.output.distance_timing", processor.getScene(x).distanceBasedTiming ? Component.translatable(
                "cam.enabled") : Component.translatable("cam.disabled")), false);
            return 0;
        }).then(Commands.argument("value", BooleanArgument.bool()).executes((x) -> {
            boolean value = BooleanArgument.getBool(x, "value");
            processor.getScene(x).distanceBasedTiming = value;
            processor.markDirty(x);
            x.getSource().sendSuccess(() -> Component.translatable("scene.distance_timing", value), false);
            return 0;
        })));
        
        if (processor.requiresSceneName())
            original.then(origin);
        
    }
    
}
