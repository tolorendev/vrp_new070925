function PlotSolution()
    J = 6;
    format bank
    xmin = -10;
    xmax = 115;
    ymin = -10;
    ymax = 115;
    
    x = [91.96597675, 4.429534833, 70.62278085, 36.3491225, 20.25312943, 65.01756495, 80.47269263, 44.25742111, 55.37454121, 90.76322566, 90.20079397, 30.9490321, 89.52208309, 81.66672711, 17, 87.27887171, 83.6627887, 96.89989373, 59.63776655, 71.83902707, 92.31240214, 73.08969445, 21.40806172, 11.83393172, 6.887087363, 43.32531433, 86.01225057, 26.93871206, 29.06518566, 7.4];
    y = [2.429480545, 86.08245321, 29.59853816, 35.03474281, 93.31407738, 94.51487113, 75.14517172, 8.050213559, 46.94397809, 52.4313392, 87.32686729, 69.92298919, 72.81256499, 32.13648462, 83.28247292, 57.62395476, 8.733175191, 45.53407853, 16.50682552, 45.48331256, 29.08620109, 63.56253827, 9.609263291, 34.78660679, 42.58023397, 52.04592848, 86.82712686, 91.63189677, 55.63919829, 24];
    
    x0 = 60;
    y0 = 60;
    
    routes = {
        [12, 15, 2, 5, 28, 6];       % Route 1
        [29, 25, 30, 24, 26];        % Route 2
        [9, 4, 23, 8, 19, 3, 20];    % Route 3
        [14, 21, 1, 17];             % Route 4
        [18, 10, 16, 22];            % Route 5
        [13, 11, 27, 7]              % Route 6
    };

    distance = zeros(J, 1);
    for j = 1:J
        XX = [0 routes{j} 0];
        for t = 2:numel(XX)
            if (t == 2)
                x1 = x0;
                y1 = y0;
            else
                x1 = x(XX(t - 1));
                y1 = y(XX(t - 1));
            end
            if (t == numel(XX))
                x2 = x0;
                y2 = y0;
            else
                x2 = x(XX(t));
                y2 = y(XX(t));
            end
            distance(j) = distance(j) + sqrt((x2 - x1)^2 + (y2 - y1)^2);
        end
    end
    totalDistance = sum(distance);
    disp(totalDistance);
    disp(distance);
    Colors = hsv(J);

    for j = 1:J
        if isempty(routes{j})
            continue;
        end

        X = [x0 x(routes{j}) x0];
        Y = [y0 y(routes{j}) y0];
        Color = 0.8 * Colors(j,:);

        plot(X, Y, '-o', ...
            'Color', Color, ...
            'LineWidth', 2, ...
            'MarkerSize', 15, ...
            'MarkerFaceColor', 'white');

        hold on;

        XX = [0 routes{j} 0];
        for t = 1:numel(XX)
            text(X(t), Y(t) + 0.1, num2str(XX(t)), 'HorizontalAlignment', 'Center', 'VerticalAlignment', 'Middle', 'FontWeight', 'bold')
        end
        hold on;

    end

    plot(x0, y0, 'ks', ...
        'LineWidth', 2, ...
        'MarkerSize', 15, ...
        'MarkerFaceColor', 'yellow');
    hold on;
    text(x0 + 0.1, y0 + 0.1, num2str(0), 'HorizontalAlignment', 'Center', 'VerticalAlignment', 'Middle', 'FontWeight', 'bold')
    text(0, 105, ['Total distance: ', num2str(totalDistance)], 'FontWeight', 'bold', 'FontSize', 14)
    hold off;
    grid on;
    axis equal;

    xlim([xmin xmax]);
    ylim([ymin ymax]);
    legend ('Route 1', 'Route 2', 'Route 3', 'Route 4', 'Route 5', 'Route 6', 'Depot')

    set(gcf, 'Position', [200 200 1000 1000])
    exportgraphics(gcf, 'C:\Users\Lykha\OneDrive\Desktop\WOA\Fig.png', 'Resolution', 8000)
end
