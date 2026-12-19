package org.gentrifiedApps.gentrifiedAppsUtil.biobuzz;

import org.firstinspires.ftc.vision.apriltag.AprilTagPoseFtc;
import org.gentrifiedApps.gentrifiedAppsUtil.classes.Vector2d;
import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes.CameraPose;
import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes.RotationVector;
import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes.TranslationalVector;

public class SKIPPYex {
    public static SKIPPY shooter = new SKIPPY();

    public static void main(String[] args) {
        Vector2d velocity = new Vector2d(0.0, 0.0);
        CameraPose pose = new CameraPose(new RotationVector(0.0, 0.0, 0.0), new TranslationalVector(0.0, 0.0, 0.0));
        // or use detection
        AprilTagPoseFtc f = shooter.atagSimulated(0.0, 0.0, 0.0);
        shooter.findTargetVector(velocity, pose, f);
    }
}
