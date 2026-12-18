# 🚀 FTC & Java Onboarding Guide for New Team Members

Welcome to the team! This onboarding guide will walk you through essential FTC programming concepts, best practices, and competition checklist items.

---

## 📚 Table of Contents
1. [Git & Repository Workflow](#1-git--repository-workflow)
2. [FTC Hardware Mapping](#2-ftc-hardware-mapping)
3. [Drive Systems & Kinematics](#3-drive-systems--kinematics)
4. [Control Loops & PID Tuning](#4-control-loops--pid-tuning)
5. [Match Pre-Flight Checklist](#5-match-pre-flight-checklist)

---

## 1. Git & Repository Workflow
* **Never commit directly to `main`!** Always create a feature branch for your work:
  ```bash
  git checkout -b feature/intake-subsystem
  ```
* **Pull before you push:** Always pull latest changes to avoid merge conflicts:
  ```bash
  git pull origin main
  ```

---

## 2. FTC Hardware Mapping
* Use the [`RobotHardware`](file:///C:/Users/Mars Robotics/StudioProjects/2026-2027-BIOBUZZ/NEWBIE/src/main/java/org/firstinspires/ftc/newbie/ftc_tutorial/architecture/RobotHardware.java) class to initialize motors and sensors cleanly without repeating code.
* Always wrap optional sensors in `try-catch` blocks to prevent field crashes if a wire gets loose!

---

## 3. Drive Systems & Kinematics
* **Robot-Centric Driving:** Forward on joystick moves robot forward relative to the robot's front nose.
* **Field-Centric Driving:** Uses IMU heading so forward on joystick **ALWAYS** moves the robot toward the alliance wall regardless of robot rotation.

---

## 4. Control Loops & PID Tuning
1. Set $K_p$, $K_i$, $K_d$, $K_f$ to `0`.
2. Increase $K_p$ until the mechanism reaches target position quickly with slight oscillation.
3. Increase $K_d$ to smooth out motion and eliminate oscillation/overshoot.
4. Add $K_f$ (Feedforward) to hold against gravity (elevators/arms) or friction.

---

## 5. Match Pre-Flight Checklist
- [ ] **Battery Check:** Main robot battery is $\ge 13.0\text{ V}$.
- [ ] **Gamepad Binding:** Controller 1 is bound to `Start + A`, Controller 2 to `Start + B`.
- [ ] **Configuration Active:** Correct Robot Configuration (`Config1`) selected on Driver Station.
- [ ] **Driver Station Connection:** Green Wi-Fi connection indicator.
