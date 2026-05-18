package com.fitlog;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Entity
@Table(name = "workout_sets")
@Getter
@Setter
@NoArgsConstructor
public class WorkoutSet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private int setNumber;
    private double weight;
    private int reps;

    public double getVolume(){
        return weight * reps;
    }
}

/*
  각 필드는 이렇게 보면 됩니다.

  - setNumber: 몇 번째 세트인지
  - weight: 사용한 무게
  - reps: 반복 횟수

  그리고 이 메서드는 해당 세트의 운동량을 계산합니다.

  public double getVolume(){
      return weight * reps;
  }

  예를 들어 벤치프레스 60kg을 10번 했다면:

  60 * 10 = 600

  즉 WorkoutSet은 “1세트에 몇 kg으로 몇 번 했는지”를 저장하고,
   그 세트의 총 볼륨을 계산하는 클래스입니다.
 */