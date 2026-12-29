package multithreading.section7.advancedlocking.learning;/*

import javafx.animation.AnimationTimer;
import javafx.animation.FillTransition;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * ReentrantLock Part 2 - User Interface Application example
 * https://www.udemy.com/java-multithreading-concurrency-performance-optimization
 * <p>
 * See README.md for instruction on how to run the application
 */
public class ReentrantLockUIPriceUpdateLauncher {
    public static void main(String[] args) {
        ReentrantLockUIPriceUpdate.main(args);
    }
}