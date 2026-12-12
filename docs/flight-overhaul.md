# 无人机飞行大修

适用版本为 Minecraft 26.3、NeoForge 26.3.0.115、JDK 25。沿用原有按键和移动协议。

## 驾驶

按住 W 仍沿镜头方向给出前进指令。转头后，机体需要时间消除原方向的速度。进弯前松开 W 可以缩小转弯半径。擦墙时仍可沿墙面滑动，正面高速碰撞会轻微回弹。

默认从 48 格开始出现干扰，64 格达到上限。距离以实际链路配置和信号模块为准。越接近边界，转头和速度调整越迟缓。最弱信号下会短暂重复画面，仪表仍可读取。原有链路边界保持生效。

## 客户端配置 → 飞行

| 选项 | 默认 | 作用 |
| --- | --- | --- |
| 旧版飞行操控 | 关 | 恢复原加减速、碰撞和鼠标响应，保留图传效果 |
| 舒适模式 | 关 | 关闭普通飞行镜头倾斜、撞击震动和速度视场变化，将图传效果降至设定值的 20% |
| 飞行镜头动感 | 1 | 调节飞行镜头反馈，0 可关闭 |
| 图传干扰强度 | 1 | 调节有电时的图传画面和杂讯，操控迟滞独立计算 |

## 回归检查

在仓库根目录使用 JDK 25 执行以下命令。

```sh
./gradlew build
python3 tools/verify_resources.py
javac -d build/flight-check src/main/java/dev/descrycraft/descrycraft/client/FlightDynamics.java tools/FlightDynamicsCheck.java
java -cp build/flight-check dev.descrycraft.descrycraft.client.FlightDynamicsCheck
```

客户端验收时先在开阔区域满速转向 90°，再低速重复，比较侧滑距离。斜擦墙面、垂直降落和正面碰墙分别检查滑动、静止和回弹。飞到链路边缘后返回，确认画面和操控恢复。断开再链接另一架无人机，检查无残留镜头偏移、杂讯或上一架的图像。切换舒适模式和旧版操控后重复。
