package app.plugbrain.android.di

import app.plugbrain.android.challenges.Challenge
import app.plugbrain.android.challenges.addition.AdditionFiveDigitsChallenge
import app.plugbrain.android.challenges.addition.AdditionFourDigitsChallenge
import app.plugbrain.android.challenges.addition.AdditionOneAndTwoDigitsChallenge
import app.plugbrain.android.challenges.addition.AdditionPlusZeroOrOneChallenge
import app.plugbrain.android.challenges.addition.AdditionSmallDoublesChallenge
import app.plugbrain.android.challenges.addition.AdditionThreeDigitsChallenge
import app.plugbrain.android.challenges.addition.AdditionTwoDigitsCarryFreeChallenge
import app.plugbrain.android.challenges.addition.AdditionTwoDigitsWithCarryChallenge
import app.plugbrain.android.challenges.addition.AdditionUnderFiveChallenge
import app.plugbrain.android.challenges.addition.AdditionUnderTenChallenge
import app.plugbrain.android.challenges.average.AverageOfThreeTwoDigitNumbersChallenge
import app.plugbrain.android.challenges.average.AverageOfTwoTwoDigitNumbersChallenge
import app.plugbrain.android.challenges.division.DivisionThreeDigitBySingleDigitChallenge
import app.plugbrain.android.challenges.division.DivisionTwoDigitBySingleDigitChallenge
import app.plugbrain.android.challenges.doubles.DoubleOfTwoDigitChallenge
import app.plugbrain.android.challenges.factory.ChallengeFactory
import app.plugbrain.android.challenges.halves.HalfOfEvenThreeDigitChallenge
import app.plugbrain.android.challenges.halves.HalfOfEvenTwoDigitChallenge
import app.plugbrain.android.challenges.missing.MissingAdditionChallenge
import app.plugbrain.android.challenges.missing.MissingDivisionChallenge
import app.plugbrain.android.challenges.missing.MissingMultiplicationChallenge
import app.plugbrain.android.challenges.missing.MissingSubtractionChallenge
import app.plugbrain.android.challenges.mixed.MixedProductMinusSingleDigitChallenge
import app.plugbrain.android.challenges.mixed.MixedProductPlusSingleDigitChallenge
import app.plugbrain.android.challenges.mixed.MixedSumInBracketsTimesSingleDigitChallenge
import app.plugbrain.android.challenges.mixed.MixedSumInBracketsTimesTwoDigitChallenge
import app.plugbrain.android.challenges.mixed.MixedTwoProductsAddedChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationByElevenChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationByFiveChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationByTenChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationByTwoChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationByZeroOrOneChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationDoubleByDoubleDigitChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationFourByFourDigitChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationSingleByDoubleDigitChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationSingleByThreeDigitChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationSingleByThreeMultipleTenDigitChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationSingleDigitByMultipleTenChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationSingleDigitByNineChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationSingleDigitByNinetyNineChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationSingleDigitByNumberEndingInNineChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationSingleDigitChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationThreeByFourDigitChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationThreeByThreeDigitChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationTwoByThreeDigitChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationTwoDigitByElevenChallenge
import app.plugbrain.android.challenges.multiplication.MultiplicationTwoDigitByElevenToNineteenChallenge
import app.plugbrain.android.challenges.percentage.PercentageFifteenOfMultipleOfTwentyChallenge
import app.plugbrain.android.challenges.percentage.PercentageQuarterOfMultipleOfFourChallenge
import app.plugbrain.android.challenges.percentage.PercentageTenOrFiftyOfMultipleOfTenChallenge
import app.plugbrain.android.challenges.percentage.PercentageTwentyOrFiveOfMultipleOfTwentyChallenge
import app.plugbrain.android.challenges.sequence.CountByOneChallenge
import app.plugbrain.android.challenges.sequence.CountByThreeToNineChallenge
import app.plugbrain.android.challenges.sequence.CountByTwoFiveOrTenChallenge
import app.plugbrain.android.challenges.sequence.CountDownBySingleDigitChallenge
import app.plugbrain.android.challenges.sequence.DoublingOrTriplingChallenge
import app.plugbrain.android.challenges.sequence.SquareNumbersChallenge
import app.plugbrain.android.challenges.sequence.SumOfPreviousTwoChallenge
import app.plugbrain.android.challenges.square.SquareChallengeEasyTwoThroughFive
import app.plugbrain.android.challenges.square.SquareChallengeEndingInFiveFifteenThroughNinetyFive
import app.plugbrain.android.challenges.square.SquareChallengeFiftyOneThroughNinetyNine
import app.plugbrain.android.challenges.square.SquareChallengeHardElevenThroughNineteen
import app.plugbrain.android.challenges.square.SquareChallengeMediumSixThroughTen
import app.plugbrain.android.challenges.square.SquareChallengeMultipleOfTenTwentyThroughNinety
import app.plugbrain.android.challenges.square.SquareChallengeTwentyOneThroughFifty
import app.plugbrain.android.challenges.square.SquareRootChallengeElevenThroughTwenty
import app.plugbrain.android.challenges.square.SquareRootChallengeTwoThroughTen
import app.plugbrain.android.challenges.substraction.SubtractFourDigitsChallenge
import app.plugbrain.android.challenges.substraction.SubtractFromSelfChallenge
import app.plugbrain.android.challenges.substraction.SubtractOneDigitChallenge
import app.plugbrain.android.challenges.substraction.SubtractThreeDigitsChallenge
import app.plugbrain.android.challenges.substraction.SubtractThreeFromTwoDigitsChallenge
import app.plugbrain.android.challenges.substraction.SubtractTwoDigitsChallenge
import app.plugbrain.android.challenges.substraction.SubtractTwoDigitsNoBorrowChallenge
import app.plugbrain.android.challenges.substraction.SubtractTwoFromOneDigitChallenge
import app.plugbrain.android.challenges.substraction.SubtractUnderFiveChallenge
import app.plugbrain.android.challenges.substraction.SubtractZeroOrOneChallenge
import app.plugbrain.android.challenges.threenumbers.ThreeSingleDigitsPlusChallenge
import app.plugbrain.android.challenges.threenumbers.ThreeSingleDigitsPlusMinusChallenge
import app.plugbrain.android.challenges.threenumbers.ThreeTwoDigitsPlusMinusChallenge
import org.koin.dsl.bind
import org.koin.dsl.module

val challengesModule = module {
  factory { AdditionPlusZeroOrOneChallenge() } bind Challenge::class
  factory { AdditionSmallDoublesChallenge() } bind Challenge::class
  factory { AdditionUnderFiveChallenge() } bind Challenge::class
  factory { AdditionUnderTenChallenge() } bind Challenge::class
  factory { AdditionOneAndTwoDigitsChallenge() } bind Challenge::class
  factory { AdditionTwoDigitsCarryFreeChallenge() } bind Challenge::class
  factory { AdditionTwoDigitsWithCarryChallenge() } bind Challenge::class
  factory { AdditionThreeDigitsChallenge() } bind Challenge::class
  factory { AdditionFourDigitsChallenge() } bind Challenge::class
  factory { AdditionFiveDigitsChallenge() } bind Challenge::class

  factory { SubtractFromSelfChallenge() } bind Challenge::class
  factory { SubtractZeroOrOneChallenge() } bind Challenge::class
  factory { SubtractUnderFiveChallenge() } bind Challenge::class
  factory { SubtractOneDigitChallenge() } bind Challenge::class
  factory { SubtractTwoFromOneDigitChallenge() } bind Challenge::class
  factory { SubtractTwoDigitsNoBorrowChallenge() } bind Challenge::class
  factory { SubtractTwoDigitsChallenge() } bind Challenge::class
  factory { SubtractThreeFromTwoDigitsChallenge() } bind Challenge::class
  factory { SubtractThreeDigitsChallenge() } bind Challenge::class
  factory { SubtractFourDigitsChallenge() } bind Challenge::class

  factory { MultiplicationByZeroOrOneChallenge() } bind Challenge::class
  factory { MultiplicationByTenChallenge() } bind Challenge::class
  factory { MultiplicationByTwoChallenge() } bind Challenge::class
  factory { MultiplicationByFiveChallenge() } bind Challenge::class
  factory { MultiplicationByElevenChallenge() } bind Challenge::class
  factory { MultiplicationTwoDigitByElevenChallenge() } bind Challenge::class
  factory { MultiplicationTwoDigitByElevenToNineteenChallenge() } bind Challenge::class
  factory { MultiplicationSingleDigitByNineChallenge() } bind Challenge::class
  factory { MultiplicationSingleDigitByNinetyNineChallenge() } bind Challenge::class
  factory { MultiplicationSingleDigitByNumberEndingInNineChallenge() } bind Challenge::class
  factory { MultiplicationSingleDigitChallenge() } bind Challenge::class
  factory { MultiplicationSingleDigitByMultipleTenChallenge() } bind Challenge::class
  factory { MultiplicationSingleByDoubleDigitChallenge() } bind Challenge::class
  factory { MultiplicationSingleByThreeMultipleTenDigitChallenge() } bind Challenge::class
  factory { MultiplicationSingleByThreeDigitChallenge() } bind Challenge::class
  factory { MultiplicationDoubleByDoubleDigitChallenge() } bind Challenge::class
  factory { MultiplicationTwoByThreeDigitChallenge() } bind Challenge::class
  factory { MultiplicationThreeByThreeDigitChallenge() } bind Challenge::class
  factory { MultiplicationThreeByFourDigitChallenge() } bind Challenge::class
  factory { MultiplicationFourByFourDigitChallenge() } bind Challenge::class

  factory { MixedProductPlusSingleDigitChallenge() } bind Challenge::class
  factory { MixedProductMinusSingleDigitChallenge() } bind Challenge::class
  factory { MixedSumInBracketsTimesSingleDigitChallenge() } bind Challenge::class
  factory { MixedTwoProductsAddedChallenge() } bind Challenge::class
  factory { MixedSumInBracketsTimesTwoDigitChallenge() } bind Challenge::class

  factory { MissingAdditionChallenge() } bind Challenge::class
  factory { MissingSubtractionChallenge() } bind Challenge::class
  factory { MissingMultiplicationChallenge() } bind Challenge::class
  factory { MissingDivisionChallenge() } bind Challenge::class

  factory { SquareChallengeEasyTwoThroughFive() } bind Challenge::class
  factory { SquareChallengeMediumSixThroughTen() } bind Challenge::class
  factory { SquareChallengeHardElevenThroughNineteen() } bind Challenge::class
  factory { SquareChallengeMultipleOfTenTwentyThroughNinety() } bind Challenge::class
  factory { SquareChallengeEndingInFiveFifteenThroughNinetyFive() } bind Challenge::class
  factory { SquareChallengeTwentyOneThroughFifty() } bind Challenge::class
  factory { SquareChallengeFiftyOneThroughNinetyNine() } bind Challenge::class
  factory { SquareRootChallengeTwoThroughTen() } bind Challenge::class
  factory { SquareRootChallengeElevenThroughTwenty() } bind Challenge::class

  factory { AverageOfTwoTwoDigitNumbersChallenge() } bind Challenge::class
  factory { AverageOfThreeTwoDigitNumbersChallenge() } bind Challenge::class

  factory { PercentageTenOrFiftyOfMultipleOfTenChallenge() } bind Challenge::class
  factory { PercentageQuarterOfMultipleOfFourChallenge() } bind Challenge::class
  factory { PercentageTwentyOrFiveOfMultipleOfTwentyChallenge() } bind Challenge::class
  factory { PercentageFifteenOfMultipleOfTwentyChallenge() } bind Challenge::class

  factory { ThreeSingleDigitsPlusMinusChallenge() } bind Challenge::class
  factory { ThreeSingleDigitsPlusChallenge() } bind Challenge::class
  factory { ThreeTwoDigitsPlusMinusChallenge() } bind Challenge::class

  factory { HalfOfEvenTwoDigitChallenge() } bind Challenge::class
  factory { DoubleOfTwoDigitChallenge() } bind Challenge::class
  factory { HalfOfEvenThreeDigitChallenge() } bind Challenge::class
  factory { DivisionTwoDigitBySingleDigitChallenge() } bind Challenge::class
  factory { DivisionThreeDigitBySingleDigitChallenge() } bind Challenge::class
  factory { CountByOneChallenge() } bind Challenge::class
  factory { CountByTwoFiveOrTenChallenge() } bind Challenge::class
  factory { CountByThreeToNineChallenge() } bind Challenge::class
  factory { CountDownBySingleDigitChallenge() } bind Challenge::class
  factory { DoublingOrTriplingChallenge() } bind Challenge::class
  factory { SquareNumbersChallenge() } bind Challenge::class
  factory { SumOfPreviousTwoChallenge() } bind Challenge::class
  // New generated challenges will be added here, do not remove

  factory {
    ChallengeFactory(
      getAll<Challenge>().map { instance ->
        { get(instance::class) }
      },
    )
  }
}
