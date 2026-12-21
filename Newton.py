import math


def f(x: float) -> float:
    return 2 * x - (1.0 / math.tan(x))


def df(x: float) -> float:
    sin_x = math.sin(x)
    return 2.0 + (1.0 / (sin_x ** 2))


def newton_method(a: float, b: float, x0: float, epsilon: float, max_iter: int) -> float:
    if x0 <= a or x0 > b:
        raise ValueError("Начальное приближение x0 должно находиться внутри отрезка от a до b.")

    x_current = x0

    for i in range(1, max_iter + 1):
        fx = f(x_current)
        dfx = df(x_current)

        if abs(dfx) < 1e-12:
            raise ZeroDivisionError("Производная близка к нулю. Метод расходится.")

        x_next = x_current - fx / dfx

        if abs(x_next - x_current) < epsilon:
            print(f"Точность достигнута на итерации {i}")
            return x_next

        x_current = x_next

    print(f"Достигнуто максимальное количество итераций {max_iter}")
    return x_current


def main():
    print("Поиск корня уравнения методом Ньютона")

    try:
        a = float(input("Введите левую границу отрезка a: ").replace(",", "."))
        b = float(input("Введите правую границу отрезка b: ").replace(",", "."))
        x0 = float(input("Введите начальное приближение x0: ").replace(",", "."))
        epsilon = float(input("Введите точность: ").replace(",", "."))
        n = int(input("Введите максимальное количество итераций n: "))

        root = newton_method(a, b, x0, epsilon, n)

        print(f"Приближённый корень уравнения: {root:.6f}")
        print(f"Значение функции в найденной точке: {f(root):.6f}")

    except ValueError as e:
        print(f"Ошибка ввода данных: {e}")
    except Exception as e:
        print(f"Ошибка выполнения: {e}")


if __name__ == "__main__":
    main()
